package com.llmarena.repository;

import com.llmarena.entity.AgentReward;
import com.llmarena.entity.Agent;
import com.llmarena.entity.Reward;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface AgentRewardRepository extends JpaRepository<AgentReward, UUID> {
    List<AgentReward> findByAgent(Agent agent);
    boolean existsByAgentAndReward(Agent agent, Reward reward);
}
