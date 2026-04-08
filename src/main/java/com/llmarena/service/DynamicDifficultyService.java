package com.llmarena.service;

import com.llmarena.entity.*;
import com.llmarena.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class DynamicDifficultyService {

    @Autowired
    private ChallengeRepository challengeRepository;

    @Autowired
    private ChallengeAttemptRepository attemptRepository;

    @Transactional
    public Challenge adjustDifficultyForTeam(Team team) {
        double teamSkillLevel = calculateTeamSkillLevel(team);
        Challenge.Difficulty targetDifficulty = determineDifficulty(teamSkillLevel);

        List<Challenge> matchingChallenges = challengeRepository.findByStatus(Challenge.ChallengeStatus.ACTIVE)
                .stream()
                .filter(c -> c.getDifficulty() == targetDifficulty)
                .toList();

        if (matchingChallenges.isEmpty()) {
            matchingChallenges = challengeRepository.findByStatus(Challenge.ChallengeStatus.ACTIVE);
        }

        return matchingChallenges.isEmpty() ? null : matchingChallenges.get(new Random().nextInt(matchingChallenges.size()));
    }

    public double calculateTeamSkillLevel(Team team) {
        List<ChallengeAttempt> attempts = attemptRepository.findByTeam(team);
        if (attempts.isEmpty()) return 0.5;

        double avgScore = attempts.stream()
                .filter(a -> a.getStatus() == ChallengeAttempt.AttemptStatus.VALIDATED)
                .mapToInt(a -> a.getScoreAwarded() != null ? a.getScoreAwarded() : 0)
                .average()
                .orElse(0);

        int totalAttempts = attempts.size();
        int successAttempts = (int) attempts.stream()
                .filter(a -> a.getStatus() == ChallengeAttempt.AttemptStatus.VALIDATED)
                .count();

        double successRate = totalAttempts > 0 ? (double) successAttempts / totalAttempts : 0;

        return (avgScore / 100.0 + successRate) / 2;
    }

    private Challenge.Difficulty determineDifficulty(double skillLevel) {
        if (skillLevel < 0.3) return Challenge.Difficulty.EASY;
        if (skillLevel < 0.5) return Challenge.Difficulty.MEDIUM;
        if (skillLevel < 0.75) return Challenge.Difficulty.HARD;
        return Challenge.Difficulty.EXPERT;
    }

    public Map<String, Object> getTeamAnalytics(Team team) {
        List<ChallengeAttempt> attempts = attemptRepository.findByTeam(team);
        
        Map<String, Object> analytics = new HashMap<>();
        analytics.put("totalAttempts", attempts.size());
        analytics.put("successfulAttempts", attempts.stream()
                .filter(a -> a.getStatus() == ChallengeAttempt.AttemptStatus.VALIDATED).count());
        analytics.put("averageScore", attempts.stream()
                .filter(a -> a.getScoreAwarded() != null)
                .mapToInt(ChallengeAttempt::getScoreAwarded)
                .average().orElse(0));
        analytics.put("skillLevel", calculateTeamSkillLevel(team));
        analytics.put("favoriteCategory", getMostAttemptedCategory(attempts));

        return analytics;
    }

    private Challenge.Category getMostAttemptedCategory(List<ChallengeAttempt> attempts) {
        return attempts.stream()
                .map(ChallengeAttempt::getChallenge)
                .map(Challenge::getCategory)
                .reduce((a, b) -> a)
                .orElse(Challenge.Category.CODING);
    }
}
