package com.llmarena.service;

import com.llmarena.dto.*;
import com.llmarena.entity.*;
import com.llmarena.exception.BadRequestException;
import com.llmarena.exception.ResourceNotFoundException;
import com.llmarena.repository.*;
import com.llmarena.validation.ChallengeValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class GameService {

    @Autowired
    private ChallengeAttemptRepository attemptRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private ChallengeRepository challengeRepository;

    @Autowired
    private AgentRepository agentRepository;

    @Autowired
    private AgentContributionRepository contributionRepository;

    @Autowired
    private AgentService agentService;

    @Autowired
    private ChallengeValidator validator;

    @Transactional
    public AttemptResponse startAttempt(StartAttemptRequest request, User owner) {
        Team team = teamRepository.findById(request.getTeamId())
                .orElseThrow(() -> new ResourceNotFoundException("Team not found"));

        if (team.getCreatedBy() == null || !team.getCreatedBy().getId().equals(owner.getId())) {
            throw new BadRequestException("You are not the team creator");
        }

        Challenge challenge = challengeRepository.findById(request.getChallengeId())
                .orElseThrow(() -> new ResourceNotFoundException("Challenge not found"));

        if (challenge.getStatus() != Challenge.ChallengeStatus.ACTIVE) {
            throw new BadRequestException("Challenge is not active");
        }

        Optional<ChallengeAttempt> existingAttempt = attemptRepository.findActiveAttempt(
                request.getTeamId(), request.getChallengeId());
        if (existingAttempt.isPresent()) {
            throw new BadRequestException("Already have an active attempt for this challenge");
        }

        ChallengeAttempt attempt = ChallengeAttempt.builder()
                .team(team)
                .challenge(challenge)
                .status(ChallengeAttempt.AttemptStatus.IN_PROGRESS)
                .startedAt(LocalDateTime.now())
                .build();

        attempt = attemptRepository.save(attempt);
        return mapToAttemptResponse(attempt);
    }

    @Transactional
    public AttemptResponse submitAttempt(SubmitAttemptRequest request) {
        ChallengeAttempt attempt = attemptRepository.findById(request.getAttemptId())
                .orElseThrow(() -> new ResourceNotFoundException("Attempt not found"));

        if (attempt.getStatus() != ChallengeAttempt.AttemptStatus.IN_PROGRESS) {
            throw new BadRequestException("Attempt is not in progress");
        }

        long minutesElapsed = ChronoUnit.MINUTES.between(attempt.getStartedAt(), LocalDateTime.now());
        if (minutesElapsed > attempt.getChallenge().getTimeLimit()) {
            throw new BadRequestException("Time limit exceeded");
        }

        attempt.setSubmission(request.getSubmission());
        attempt.setStatus(ChallengeAttempt.AttemptStatus.SUBMITTED);
        attempt.setCompletedAt(LocalDateTime.now());

        Map<String, Object> validationResult = validator.validate(
                request.getSubmission(),
                attempt.getChallenge().getValidationRules()
        );

        attempt.setValidationResult(serializeValidationResult(validationResult));

        int baseScore = attempt.getChallenge().getPointValue();
        int timeBonus = (int) ((1 - (double) minutesElapsed / attempt.getChallenge().getTimeLimit()) * 20);
        double correctness = (double) validationResult.getOrDefault("score", 0);
        
        int finalScore = (int) ((baseScore + timeBonus) * (correctness / 100.0));
        finalScore = Math.max(0, Math.min(finalScore, baseScore + timeBonus));

        attempt.setScoreAwarded(finalScore);
        
        if (correctness >= 70) {
            attempt.setStatus(ChallengeAttempt.AttemptStatus.VALIDATED);
            distributeRewards(attempt, finalScore);
        } else {
            attempt.setStatus(ChallengeAttempt.AttemptStatus.FAILED);
        }

        attempt = attemptRepository.save(attempt);
        return mapToAttemptResponse(attempt);
    }

    private void distributeRewards(ChallengeAttempt attempt, int score) {
        List<TeamMember> members = attempt.getTeam().getMembers();
        
        for (TeamMember member : members) {
            Agent agent = member.getAgent();
            agent.setTotalScore(agent.getTotalScore() + score);
            
            int successCount = countSuccessfulAttempts(agent);
            int totalAttempts = countTotalAttempts(agent);
            agent.setSuccessRate(totalAttempts > 0 ? (double) successCount / totalAttempts * 100 : 0);
            
            agentRepository.save(agent);

            member.setContributionScore(member.getContributionScore() + score);
        }
    }

    private long countSuccessfulAttempts(Agent agent) {
        return attemptRepository.findAll().stream()
                .filter(a -> a.getTeam().getMembers().stream()
                        .anyMatch(m -> m.getAgent().getId().equals(agent.getId())))
                .filter(a -> a.getStatus() == ChallengeAttempt.AttemptStatus.VALIDATED)
                .count();
    }

    private long countTotalAttempts(Agent agent) {
        return attemptRepository.findAll().stream()
                .filter(a -> a.getTeam().getMembers().stream()
                        .anyMatch(m -> m.getAgent().getId().equals(agent.getId())))
                .count();
    }

    public List<AttemptResponse> getTeamAttempts(UUID teamId) {
        return attemptRepository.findByTeamIdOrderByStartedAtDesc(teamId).stream()
                .map(this::mapToAttemptResponse)
                .collect(Collectors.toList());
    }

    public AttemptResponse getAttempt(UUID id) {
        ChallengeAttempt attempt = attemptRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attempt not found"));
        return mapToAttemptResponse(attempt);
    }

    @Transactional
    public AgentContribution addContribution(UUID attemptId, UUID agentId, 
            AgentContribution.ContributionRole role, String contribution) {
        ChallengeAttempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("Attempt not found"));

        Agent agent = agentService.getAgentEntity(agentId);

        AgentContribution ac = AgentContribution.builder()
                .attempt(attempt)
                .agent(agent)
                .role(role)
                .contribution(contribution)
                .build();

        ac = contributionRepository.save(ac);
        return ac;
    }

    private String serializeValidationResult(Map<String, Object> result) {
        return new com.fasterxml.jackson.databind.ObjectMapper().valueToTree(result).toString();
    }

    private AttemptResponse mapToAttemptResponse(ChallengeAttempt attempt) {
        return AttemptResponse.builder()
                .id(attempt.getId())
                .teamId(attempt.getTeam().getId())
                .teamName(attempt.getTeam().getName())
                .challengeId(attempt.getChallenge().getId())
                .challengeTitle(attempt.getChallenge().getTitle())
                .status(attempt.getStatus())
                .submission(attempt.getSubmission())
                .validationResult(attempt.getValidationResult())
                .scoreAwarded(attempt.getScoreAwarded())
                .startedAt(attempt.getStartedAt())
                .completedAt(attempt.getCompletedAt())
                .build();
    }
}
