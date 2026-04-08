package com.llmarena.repository;

import com.llmarena.entity.Agent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface AgentRepository extends JpaRepository<Agent, UUID> {
    List<Agent> findByOwnerId(UUID ownerId);
    List<Agent> findByStatus(Agent.AgentStatus status);
    List<Agent> findByOwnerIdAndStatus(UUID ownerId, Agent.AgentStatus status);
}
