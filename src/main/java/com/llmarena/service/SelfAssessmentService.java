package com.llmarena.service;

import com.llmarena.entity.*;
import com.llmarena.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class SelfAssessmentService {

    @Autowired
    private AgentSelfAssessmentRepository assessmentRepository;

    @Autowired
    private ChallengeAttemptRepository attemptRepository;

    @Transactional
    public AgentSelfAssessment submitAssessment(UUID attemptId, Agent agent,
            String selfEvaluation, Double confidenceLevel, Double estimatedCorrectness,
            Integer difficultyRating, Integer timeEstimate) {
        
        ChallengeAttempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new RuntimeException("Attempt not found"));

        AgentSelfAssessment assessment = AgentSelfAssessment.builder()
                .attempt(attempt)
                .agent(agent)
                .selfEvaluation(selfEvaluation)
                .confidenceLevel(confidenceLevel)
                .estimatedCorrectness(estimatedCorrectness)
                .difficultyRating(difficultyRating)
                .timeEstimateSeconds(timeEstimate)
                .build();

        return assessmentRepository.save(assessment);
    }

    @Transactional
    public void finalizeAssessment(UUID assessmentId, Integer actualTime) {
        AgentSelfAssessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new RuntimeException("Assessment not found"));

        assessment.setActualTimeSeconds(actualTime);

        double actualCorrectness = 0;
        if (assessment.getAttempt().getValidationResult() != null) {
            actualCorrectness = extractScore(assessment.getAttempt().getValidationResult());
        }

        assessment.setAccuracyDelta(assessment.getEstimatedCorrectness() - actualCorrectness);
        assessmentRepository.save(assessment);
    }

    public List<AgentSelfAssessment> getAgentAssessments(UUID agentId) {
        return assessmentRepository.findByAgentId(agentId);
    }

    public Map<String, Double> getAssessmentAccuracy(UUID agentId) {
        List<AgentSelfAssessment> assessments = assessmentRepository.findByAgentId(agentId);
        
        if (assessments.isEmpty()) {
            return Map.of("avgDelta", 0.0, "accuracy", 0.0);
        }

        double avgDelta = assessments.stream()
                .mapToDouble(a -> Math.abs(a.getAccuracyDelta() != null ? a.getAccuracyDelta() : 0))
                .average().orElse(0);

        double accuracy = 100 - (avgDelta * 100);

        return Map.of("avgDelta", avgDelta, "accuracy", Math.max(0, accuracy));
    }

    private double extractScore(String validationResult) {
        try {
            if (validationResult.contains("score")) {
                String score = validationResult.substring(
                        validationResult.indexOf("score") + 7,
                        validationResult.indexOf("score") + 10
                ).replaceAll("[^0-9]", "");
                return Double.parseDouble(score);
            }
        } catch (Exception e) {
        }
        return 50.0;
    }
}
