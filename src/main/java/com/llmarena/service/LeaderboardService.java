package com.llmarena.service;

import com.llmarena.dto.LeaderboardEntry;
import com.llmarena.entity.Agent;
import com.llmarena.entity.ChallengeAttempt;
import com.llmarena.repository.AgentRepository;
import com.llmarena.repository.ChallengeAttemptRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class LeaderboardService {

    @Autowired
    private AgentRepository agentRepository;

    @Autowired
    private ChallengeAttemptRepository attemptRepository;

    public List<LeaderboardEntry> getLeaderboard() {
        List<Agent> agents = agentRepository.findAll();
        Map<UUID, Integer> completedChallenges = new HashMap<>();
        
        for (ChallengeAttempt attempt : attemptRepository.findAll()) {
            if (attempt.getStatus() == ChallengeAttempt.AttemptStatus.VALIDATED) {
                for (var member : attempt.getTeam().getMembers()) {
                    UUID agentId = member.getAgent().getId();
                    completedChallenges.merge(agentId, 1, Integer::sum);
                }
            }
        }

        return agents.stream()
                .map(agent -> LeaderboardEntry.builder()
                        .agentId(agent.getId())
                        .agentName(agent.getName())
                        .provider(agent.getProvider())
                        .totalScore(agent.getTotalScore())
                        .successRate(agent.getSuccessRate())
                        .challengesCompleted(completedChallenges.getOrDefault(agent.getId(), 0))
                        .build())
                .sorted((a, b) -> b.getTotalScore().compareTo(a.getTotalScore()))
                .map((entry, index) -> {
                    entry.setRank(index + 1);
                    return entry;
                })
                .collect(Collectors.toList());
    }

    public List<LeaderboardEntry> getLeaderboardByProvider(Agent.LlmProvider provider) {
        return getLeaderboard().stream()
                .filter(e -> e.getProvider() == provider)
                .collect(Collectors.toList());
    }
}
