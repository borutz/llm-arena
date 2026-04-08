package com.llmarena.repository;

import com.llmarena.entity.AgentContribution;
import com.llmarena.entity.ChallengeAttempt;
import com.llmarena.entity.Agent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface AgentContributionRepository extends JpaRepository<AgentContribution, UUID> {
    List<AgentContribution> findByAttempt(ChallengeAttempt attempt);
    List<AgentContribution> findByAgent(Agent agent);
    
    @Query("SELECT ac FROM AgentContribution ac WHERE ac.attempt.id = :attemptId ORDER BY ac.createdAt")
    List<AgentContribution> findByAttemptIdOrderByCreatedAt(@Param("attemptId") UUID attemptId);
    
    @Query("SELECT SUM(ac.scoreContribution) FROM AgentContribution ac WHERE ac.agent.id = :agentId")
    Long sumScoreByAgentId(@Param("agentId") UUID agentId);
}
