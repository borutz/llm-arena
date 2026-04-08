package com.llmarena.repository;

import com.llmarena.entity.AgentTool;
import com.llmarena.entity.Agent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface AgentToolRepository extends JpaRepository<AgentTool, UUID> {
    List<AgentTool> findByAgent(Agent agent);
    List<AgentTool> findByAgentAndIsEnabledTrue(Agent agent);
}
