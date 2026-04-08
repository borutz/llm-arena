package com.llmarena.service;

import com.llmarena.entity.*;
import com.llmarena.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class ReasoningChainService {

    @Autowired
    private ReasoningChainRepository chainRepository;

    @Autowired
    private ChallengeAttemptRepository attemptRepository;

    @Transactional
    public ReasoningChain addThought(UUID attemptId, Agent agent, String thought,
            ReasoningChain.StepType stepType, UUID parentStepId, Double confidenceScore) {
        ChallengeAttempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new RuntimeException("Attempt not found"));

        List<ReasoningChain> existingSteps = chainRepository.findByAttemptIdOrderByStepNumberAsc(attemptId);
        int nextStep = existingSteps.isEmpty() ? 1 : existingSteps.get(existingSteps.size() - 1).getStepNumber() + 1;

        ReasoningChain chain = ReasoningChain.builder()
                .attempt(attempt)
                .agent(agent)
                .thought(thought)
                .stepNumber(nextStep)
                .stepType(stepType)
                .parentStepId(parentStepId)
                .confidenceScore(confidenceScore != null ? confidenceScore : 0.5)
                .build();

        return chainRepository.save(chain);
    }

    public List<ReasoningChain> getChain(UUID attemptId) {
        return chainRepository.findByAttemptIdOrderByStepNumberAsc(attemptId);
    }

    @Transactional
    public ReasoningChain validateStep(UUID stepId, Boolean isValid, String notes) {
        ReasoningChain chain = chainRepository.findById(stepId)
                .orElseThrow(() -> new RuntimeException("Step not found"));
        chain.setIsValidated(true);
        chain.setValidationNotes(notes);
        return chainRepository.save(chain);
    }

    public double getChainValidityScore(UUID attemptId) {
        List<ReasoningChain> steps = chainRepository.findByAttemptIdOrderByStepNumberAsc(attemptId);
        if (steps.isEmpty()) return 0;

        double validSteps = steps.stream().filter(s -> Boolean.TRUE.equals(s.getIsValidated())).count();
        return (validSteps / steps.size()) * 100;
    }

    public String exportChainAsText(UUID attemptId) {
        List<ReasoningChain> steps = chainRepository.findByAttemptIdOrderByStepNumberAsc(attemptId);
        StringBuilder sb = new StringBuilder();
        for (ReasoningChain step : steps) {
            sb.append(String.format("[Step %d - %s] %s%n", 
                    step.getStepNumber(), step.getStepType(), step.getThought()));
        }
        return sb.toString();
    }
}
