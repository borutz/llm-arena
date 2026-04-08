package com.llmarena.service;

import com.llmarena.entity.*;
import com.llmarena.repository.*;
import com.llmarena.exception.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class DebateService {

    @Autowired
    private DebateRepository debateRepository;

    @Autowired
    private DebateArgumentRepository argumentRepository;

    @Transactional
    public Debate createDebate(String topic, Team teamPro, Team teamCon, Integer roundLimit) {
        Debate debate = Debate.builder()
                .topic(topic)
                .teamPro(teamPro)
                .teamCon(teamCon)
                .roundLimit(roundLimit != null ? roundLimit : 5)
                .status(Debate.DebateStatus.SCHEDULED)
                .build();
        return debateRepository.save(debate);
    }

    @Transactional
    public DebateArgument submitArgument(UUID debateId, Team team, String argument, 
            DebateArgument.Stance stance, Boolean isRebuttal) {
        Debate debate = debateRepository.findById(debateId)
                .orElseThrow(() -> new ResourceNotFoundException("Debate not found"));

        if (debate.getStatus() != Debate.DebateStatus.IN_PROGRESS) {
            throw new BadRequestException("Debate is not in progress");
        }

        if (!team.getId().equals(debate.getTeamPro().getId()) && 
            !team.getId().equals(debate.getTeamCon().getId())) {
            throw new BadRequestException("Team is not part of this debate");
        }

        DebateArgument.Stance correctStance = team.getId().equals(debate.getTeamPro().getId()) 
            ? DebateArgument.Stance.PRO : DebateArgument.Stance.CON;

        DebateArgument debateArgument = DebateArgument.builder()
                .debate(debate)
                .team(team)
                .argument(argument)
                .roundNumber(debate.getCurrentRound())
                .stance(correctStance)
                .isRebuttal(isRebuttal != null && isRebuttal)
                .build();

        debateArgument = argumentRepository.save(debateArgument);

        if (argumentRepository.findByDebateIdAndTeamId(debateId, debate.getTeamPro().getId()).size() ==
            argumentRepository.findByDebateIdAndTeamId(debateId, debate.getTeamCon().getId()).size()) {
            debate.setCurrentRound(debate.getCurrentRound() + 1);
            if (debate.getCurrentRound() >= debate.getRoundLimit()) {
                debate.setStatus(Debate.DebateStatus.VOTING);
            }
            debateRepository.save(debate);
        }

        return debateArgument;
    }

    @Transactional
    public Debate startDebate(UUID debateId) {
        Debate debate = debateRepository.findById(debateId)
                .orElseThrow(() -> new ResourceNotFoundException("Debate not found"));
        debate.setStatus(Debate.DebateStatus.IN_PROGRESS);
        debate.setCurrentRound(1);
        return debateRepository.save(debate);
    }

    @Transactional
    public Debate concludeDebate(UUID debateId) {
        Debate debate = debateRepository.findById(debateId)
                .orElseThrow(() -> new ResourceNotFoundException("Debate not found"));

        List<DebateArgument> proArgs = argumentRepository.findByDebateIdAndTeamId(
                debateId, debate.getTeamPro().getId());
        List<DebateArgument> conArgs = argumentRepository.findByDebateIdAndTeamId(
                debateId, debate.getTeamCon().getId());

        int proScore = proArgs.stream().mapToInt(a -> a.getScore() != null ? a.getScore() : 0).sum();
        int conScore = conArgs.stream().mapToInt(a -> a.getScore() != null ? a.getScore() : 0).sum();

        debate.setProScore(proScore);
        debate.setConScore(conScore);
        debate.setWinner(proScore > conScore ? debate.getTeamPro() : debate.getTeamCon());
        debate.setStatus(Debate.DebateStatus.COMPLETED);
        debate.setEndsAt(LocalDateTime.now());

        return debateRepository.save(debate);
    }

    public List<DebateArgument> getDebateArguments(UUID debateId) {
        return argumentRepository.findByDebateIdOrderByRoundNumberAscCreatedAtAsc(debateId);
    }

    public Debate getDebate(UUID id) {
        return debateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Debate not found"));
    }
}
