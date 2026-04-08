package com.llmarena.service;

import com.llmarena.entity.*;
import com.llmarena.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class ReplayService {

    @Autowired
    private AttemptReplayRepository replayRepository;

    @Autowired
    private ChallengeAttemptRepository attemptRepository;

    @Autowired
    private AgentContributionRepository contributionRepository;

    @Transactional
    public AttemptReplay createReplay(UUID attemptId) {
        ChallengeAttempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new RuntimeException("Attempt not found"));

        List<AgentContribution> contributions = contributionRepository
                .findByAttemptIdOrderByCreatedAt(attemptId);

        List<String> events = new ArrayList<>();
        for (AgentContribution contribution : contributions) {
            events.add(String.format(
                    "{\"agent\":\"%s\",\"role\":\"%s\",\"contribution\":\"%s\",\"timestamp\":\"%s\"}",
                    contribution.getAgent().getName(),
                    contribution.getRole(),
                    contribution.getContribution().replace("\"", "'"),
                    contribution.getCreatedAt()
            ));
        }

        int duration = 0;
        if (attempt.getCompletedAt() != null && attempt.getStartedAt() != null) {
            duration = (int) java.time.Duration.between(
                    attempt.getStartedAt(), attempt.getCompletedAt()).getSeconds();
        }

        AttemptReplay replay = AttemptReplay.builder()
                .attempt(attempt)
                .events(events)
                .durationSeconds(duration)
                .finalScore(attempt.getScoreAwarded())
                .build();

        return replayRepository.save(replay);
    }

    public AttemptReplay getReplay(UUID attemptId) {
        return replayRepository.findByAttemptId(attemptId)
                .orElseGet(() -> createReplay(attemptId));
    }

    public Map<String, Object> getReplayTimeline(UUID attemptId) {
        AttemptReplay replay = getReplay(attemptId);
        List<Map<String, Object>> timeline = new ArrayList<>();

        int eventIndex = 0;
        for (String event : replay.getEvents()) {
            timeline.add(Map.of(
                    "order", eventIndex++,
                    "data", event,
                    "timestamp", replay.getCreatedAt().plusSeconds(eventIndex * 5)
            ));
        }

        return Map.of(
                "events", timeline,
                "duration", replay.getDurationSeconds(),
                "finalScore", replay.getFinalScore()
        );
    }
}
