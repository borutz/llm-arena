package com.llmarena.repository;

import com.llmarena.entity.AgentMemory;
import com.llmarena.entity.Agent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface AgentMemoryRepository extends JpaRepository<AgentMemory, UUID> {
    List<AgentMemory> findByAgentOrderByCreatedAtDesc(Agent agent);
    
    @Query("SELECT am FROM AgentMemory am WHERE am.agent = :agent ORDER BY am.importanceScore DESC, am.lastUsed DESC")
    List<AgentMemory> findRelevantMemories(@Param("agent") Agent agent);
    
    @Query("SELECT am FROM AgentMemory am WHERE am.agent.id = :agentId ORDER BY am.lastUsed DESC")
    List<AgentMemory> findByAgentIdOrderByLastUsed(@Param("agentId") UUID agentId);
}
