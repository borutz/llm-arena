package com.llmarena.controller;

import com.llmarena.entity.*;
import com.llmarena.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/reasoning")
public class ReasoningController {

    @Autowired
    private ReasoningChainService reasoningService;

    @PostMapping("/attempt/{attemptId}/thought")
    public ResponseEntity<ReasoningChain> addThought(
            @PathVariable UUID attemptId,
            @RequestParam UUID agentId,
            @RequestBody String thought,
            @RequestParam ReasoningChain.StepType stepType,
            @RequestParam(required = false) UUID parentStepId,
            @RequestParam(defaultValue = "0.5") Double confidenceScore) {
        Agent agent = new Agent();
        agent.setId(agentId);
        return ResponseEntity.ok(reasoningService.addThought(attemptId, agent, thought, stepType, parentStepId, confidenceScore));
    }

    @GetMapping("/attempt/{attemptId}")
    public ResponseEntity<List<ReasoningChain>> getChain(@PathVariable UUID attemptId) {
        return ResponseEntity.ok(reasoningService.getChain(attemptId));
    }

    @GetMapping("/attempt/{attemptId}/export")
    public ResponseEntity<String> exportChain(@PathVariable UUID attemptId) {
        return ResponseEntity.ok(reasoningService.exportChainAsText(attemptId));
    }

    @GetMapping("/attempt/{attemptId}/score")
    public ResponseEntity<Double> getValidityScore(@PathVariable UUID attemptId) {
        return ResponseEntity.ok(reasoningService.getChainValidityScore(attemptId));
    }
}

@RestController
@RequestMapping("/api/daily")
public class DailyChallengeController {

    @Autowired
    private DailyChallengeService dailyChallengeService;

    @GetMapping("/today")
    public ResponseEntity<DailyChallenge> getTodayChallenge() {
        return ResponseEntity.ok(dailyChallengeService.getTodayChallenge());
    }

    @GetMapping("/recent")
    public ResponseEntity<List<DailyChallenge>> getRecentChallenges(
            @RequestParam(defaultValue = "7") int days) {
        return ResponseEntity.ok(dailyChallengeService.getRecentChallenges(days));
    }
}

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    @Autowired
    private DynamicDifficultyService difficultyService;

    @GetMapping("/team/{teamId}/suggestion")
    public ResponseEntity<Challenge> getSuggestedChallenge(@PathVariable UUID teamId) {
        Team team = new Team();
        team.setId(teamId);
        return ResponseEntity.ok(difficultyService.adjustDifficultyForTeam(team));
    }

    @GetMapping("/team/{teamId}/analytics")
    public ResponseEntity<Map<String, Object>> getTeamAnalytics(@PathVariable UUID teamId) {
        Team team = new Team();
        team.setId(teamId);
        return ResponseEntity.ok(difficultyService.getTeamAnalytics(team));
    }
}

@RestController
@RequestMapping("/api/assessment")
public class SelfAssessmentController {

    @Autowired
    private SelfAssessmentService assessmentService;

    @PostMapping("/attempt/{attemptId}")
    public ResponseEntity<AgentSelfAssessment> submitAssessment(
            @PathVariable UUID attemptId,
            @RequestParam UUID agentId,
            @RequestBody Map<String, Object> assessment) {
        Agent agent = new Agent();
        agent.setId(agentId);
        return ResponseEntity.ok(assessmentService.submitAssessment(
                attemptId, agent,
                (String) assessment.get("selfEvaluation"),
                (Double) assessment.get("confidenceLevel"),
                (Double) assessment.get("estimatedCorrectness"),
                (Integer) assessment.get("difficultyRating"),
                (Integer) assessment.get("timeEstimate")));
    }

    @GetMapping("/agent/{agentId}")
    public ResponseEntity<Map<String, Double>> getAccuracy(@PathVariable UUID agentId) {
        return ResponseEntity.ok(assessmentService.getAssessmentAccuracy(agentId));
    }
}

@RestController
@RequestMapping("/api/voting")
public class VotingController {

    @Autowired
    private VotingService votingService;

    @PostMapping("/session")
    public ResponseEntity<Map<String, UUID>> createSession(
            @RequestParam UUID challengeId) {
        Challenge challenge = new Challenge();
        challenge.setId(challengeId);
        UUID sessionId = votingService.createVotingSession(challenge);
        return ResponseEntity.ok(Map.of("sessionId", sessionId));
    }

    @PostMapping("/session/{sessionId}/vote")
    public ResponseEntity<LlmVote> castVote(
            @PathVariable UUID sessionId,
            @RequestParam UUID voterAgentId,
            @RequestParam UUID votedAgentId,
            @RequestParam Integer score,
            @RequestBody String reasoning) {
        Agent voterAgent = new Agent();
        voterAgent.setId(voterAgentId);
        return ResponseEntity.ok(votingService.castVote(sessionId, voterAgent, votedAgentId, score, reasoning));
    }

    @PostMapping("/session/{sessionId}/finalize")
    public ResponseEntity<Map<UUID, Integer>> finalizeVoting(@PathVariable UUID sessionId) {
        return ResponseEntity.ok(votingService.finalizeVoting(sessionId));
    }
}

@RestController
@RequestMapping("/api/spectate")
public class SpectatorController {

    @Autowired
    private SpectatorService spectatorService;

    @PostMapping("/session/{attemptId}")
    public ResponseEntity<Map<String, String>> createSession(@PathVariable UUID attemptId) {
        return ResponseEntity.ok(Map.of("token", spectatorService.getSpectatorToken(attemptId)));
    }

    @GetMapping("/viewers/{attemptId}")
    public ResponseEntity<Integer> getViewerCount(@PathVariable UUID attemptId) {
        return ResponseEntity.ok(spectatorService.getViewerCount(attemptId));
    }
}

@RestController
@RequestMapping("/api/replay")
public class ReplayController {

    @Autowired
    private ReplayService replayService;

    @GetMapping("/{attemptId}")
    public ResponseEntity<AttemptReplay> getReplay(@PathVariable UUID attemptId) {
        return ResponseEntity.ok(replayService.getReplay(attemptId));
    }

    @GetMapping("/{attemptId}/timeline")
    public ResponseEntity<Map<String, Object>> getTimeline(@PathVariable UUID attemptId) {
        return ResponseEntity.ok(replayService.getReplayTimeline(attemptId));
    }
}
