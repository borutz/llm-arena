package com.llmarena.service;

import com.llmarena.entity.*;
import com.llmarena.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AchievementService {

    @Autowired
    private AchievementRepository achievementRepository;

    @Autowired
    private AgentAchievementRepository agentAchievementRepository;

    @Autowired
    private AgentRepository agentRepository;

    @Transactional
    public List<Achievement> checkAndAwardAchievements(Agent agent) {
        List<Achievement> awarded = new ArrayList<>();
        List<Achievement> achievements = achievementRepository.findByIsActiveTrue();

        for (Achievement achievement : achievements) {
            if (!hasAchievement(agent, achievement)) {
                if (checkCriteria(agent, achievement)) {
                    awardAchievement(agent, achievement);
                    awarded.add(achievement);
                }
            }
        }

        return awarded;
    }

    private boolean hasAchievement(Agent agent, Achievement achievement) {
        return agentAchievementRepository.existsByAgentAndAchievementId(agent, achievement.getId());
    }

    private boolean checkCriteria(Agent agent, Achievement achievement) {
        if (achievement.getCriteriaType() == null) {
            return false;
        }

        switch (achievement.getCriteriaType()) {
            case "CHALLENGES_COMPLETED":
                return agent.getSuccessRate() > 0 && agent.getTotalScore() >= achievement.getCriteriaValue();
            case "PERFECT_SCORES":
                return countPerfectScores(agent) >= achievement.getCriteriaValue();
            case "WIN_STREAK":
                return getCurrentStreak(agent) >= achievement.getCriteriaValue();
            default:
                return false;
        }
    }

    @Transactional
    public void awardAchievement(Agent agent, Achievement achievement) {
        if (!hasAchievement(agent, achievement)) {
            AgentAchievement agentAchievement = AgentAchievement.builder()
                    .agent(agent)
                    .achievement(achievement)
                    .build();
            agentAchievementRepository.save(agentAchievement);

            if (achievement.getPointValue() != null) {
                agent.setTotalScore(agent.getTotalScore() + achievement.getPointValue());
                agentRepository.save(agent);
            }
        }
    }

    public List<Achievement> getAgentAchievements(Agent agent) {
        return agentAchievementRepository.findByAgent(agent).stream()
                .map(AgentAchievement::getAchievement)
                .collect(Collectors.toList());
    }

    public List<Achievement> getAllAchievements() {
        return achievementRepository.findByIsSecretFalseAndIsActiveTrue();
    }

    private int countPerfectScores(Agent agent) {
        return (int) (agent.getTotalScore() / 100);
    }

    private int getCurrentStreak(Agent agent) {
        return Math.min(10, agent.getSuccessRate().intValue() / 10);
    }
}
