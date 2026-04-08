package com.llmarena.repository;

import com.llmarena.entity.AgentEvolution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface AgentEvolutionRepository extends JpaRepository<AgentEvolution, UUID> {
    List<AgentEvolution> findByStatus(AgentEvolution.EvolutionStatus status);
}
