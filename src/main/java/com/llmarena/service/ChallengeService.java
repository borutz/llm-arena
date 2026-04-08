package com.llmarena.service;

import com.llmarena.dto.*;
import com.llmarena.entity.*;
import com.llmarena.exception.BadRequestException;
import com.llmarena.exception.ResourceNotFoundException;
import com.llmarena.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ChallengeService {

    @Autowired
    private ChallengeRepository challengeRepository;

    @Transactional
    public ChallengeResponse createChallenge(ChallengeRequest request) {
        Challenge challenge = Challenge.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .difficulty(request.getDifficulty())
                .category(request.getCategory())
                .problemStatement(request.getProblemStatement())
                .validationRules(request.getValidationRules())
                .requiredCapabilities(request.getRequiredCapabilities())
                .pointValue(request.getPointValue() != null ? request.getPointValue() : 100)
                .timeLimit(request.getTimeLimit() != null ? request.getTimeLimit() : 30)
                .status(Challenge.ChallengeStatus.ACTIVE)
                .build();

        challenge = challengeRepository.save(challenge);
        return mapToResponse(challenge);
    }

    public List<ChallengeResponse> getAllChallenges() {
        return challengeRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<ChallengeResponse> getActiveChallenges() {
        return challengeRepository.findByStatus(Challenge.ChallengeStatus.ACTIVE).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public ChallengeResponse getChallenge(UUID id) {
        Challenge challenge = challengeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Challenge not found"));
        return mapToResponse(challenge);
    }

    public List<ChallengeResponse> getChallengesByDifficulty(Challenge.Difficulty difficulty) {
        return challengeRepository.findByDifficulty(difficulty).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<ChallengeResponse> getChallengesByCategory(Challenge.Category category) {
        return challengeRepository.findByCategory(category).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public Challenge getChallengeEntity(UUID id) {
        return challengeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Challenge not found"));
    }

    @Transactional
    public ChallengeResponse updateChallenge(UUID id, ChallengeRequest request) {
        Challenge challenge = challengeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Challenge not found"));

        challenge.setTitle(request.getTitle());
        challenge.setDescription(request.getDescription());
        challenge.setDifficulty(request.getDifficulty());
        challenge.setCategory(request.getCategory());
        challenge.setProblemStatement(request.getProblemStatement());
        challenge.setValidationRules(request.getValidationRules());
        challenge.setRequiredCapabilities(request.getRequiredCapabilities());
        challenge.setPointValue(request.getPointValue());
        challenge.setTimeLimit(request.getTimeLimit());

        challenge = challengeRepository.save(challenge);
        return mapToResponse(challenge);
    }

    private ChallengeResponse mapToResponse(Challenge challenge) {
        return ChallengeResponse.builder()
                .id(challenge.getId())
                .title(challenge.getTitle())
                .description(challenge.getDescription())
                .difficulty(challenge.getDifficulty())
                .category(challenge.getCategory())
                .problemStatement(challenge.getProblemStatement())
                .requiredCapabilities(challenge.getRequiredCapabilities())
                .pointValue(challenge.getPointValue())
                .timeLimit(challenge.getTimeLimit())
                .status(challenge.getStatus())
                .createdAt(challenge.getCreatedAt())
                .build();
    }
}
