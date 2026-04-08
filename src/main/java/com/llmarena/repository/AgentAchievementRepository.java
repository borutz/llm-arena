package com.llmarena.repository;

import com.llmarena.entity.AgentAchievement;
import com.llmarena.entity.Agent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface AgentAchievementRepository extends JpaRepository<AgentAchievement, UUID> {
    List<AgentAchievement> findByAgent(Agent agent);
    boolean existsByAgentAndAchievementId(Agent agent, UUID achievementId);
    long countByAgent(Agent agent);
}
