package com.llmarena.repository;

import com.llmarena.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DebateRepository extends JpaRepository<Debate, UUID> {
    List<Debate> findByStatus(Debate.DebateStatus status);
    Optional<Debate> findByTeamProIdOrTeamConId(UUID team1, UUID team2);
}

@Repository
public interface DebateArgumentRepository extends JpaRepository<DebateArgument, UUID> {
    List<DebateArgument> findByDebateIdOrderByRoundNumberAscCreatedAtAsc(UUID debateId);
    List<DebateArgument> findByDebateIdAndTeamId(UUID debateId, UUID teamId);
}

@Repository
public interface CodeBattleRepository extends JpaRepository<CodeBattle, UUID> {
    List<CodeBattle> findByStatus(CodeBattle.BattleStatus status);
}

@Repository
public interface CodeSubmissionRepository extends JpaRepository<CodeSubmission, UUID> {
    List<CodeSubmission> findByBattleId(UUID battleId);
    List<CodeSubmission> findByTeamId(UUID teamId);
}

@Repository
public interface ReasoningChainRepository extends JpaRepository<ReasoningChain, UUID> {
    List<ReasoningChain> findByAttemptIdOrderByStepNumberAsc(UUID attemptId);
    List<ReasoningChain> findByAgentId(UUID agentId);
    List<ReasoningChain> findByAttemptId(UUID attemptId);
}

@Repository
public interface AgentSelfAssessmentRepository extends JpaRepository<AgentSelfAssessment, UUID> {
    List<AgentSelfAssessment> findByAttemptId(UUID attemptId);
    List<AgentSelfAssessment> findByAgentId(UUID agentId);
}

@Repository
public interface LlmVoteRepository extends JpaRepository<LlmVote, UUID> {
    List<LlmVote> findByVotingSessionId(UUID sessionId);
}

@Repository
public interface DailyChallengeRepository extends JpaRepository<DailyChallenge, UUID> {
    Optional<DailyChallenge> findByChallengeDate(java.time.LocalDate date);
}

@Repository
public interface AgentAvatarRepository extends JpaRepository<AgentAvatar, UUID> {
    Optional<AgentAvatar> findByAgentId(UUID agentId);
}

@Repository
public interface WebhookSubscriptionRepository extends JpaRepository<WebhookSubscription, UUID> {
    List<WebhookSubscription> findByIsActiveTrue();
    List<WebhookSubscription> findByEventsContaining(String event);
}

@Repository
public interface SpectatorSessionRepository extends JpaRepository<SpectatorSession, UUID> {
    Optional<SpectatorSession> findByAttemptId(UUID attemptId);
    Optional<SpectatorSession> findBySpectatorToken(String token);
}

@Repository
public interface AttemptReplayRepository extends JpaRepository<AttemptReplay, UUID> {
    Optional<AttemptReplay> findByAttemptId(UUID attemptId);
}
