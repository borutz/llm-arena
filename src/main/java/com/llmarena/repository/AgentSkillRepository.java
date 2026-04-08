package com.llmarena.repository;

import com.llmarena.entity.AgentSkill;
import com.llmarena.entity.Agent;
import com.llmarena.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AgentSkillRepository extends JpaRepository<AgentSkill, UUID> {
    List<AgentSkill> findByAgent(Agent agent);
    Optional<AgentSkill> findByAgentAndSkill(Agent agent, Skill skill);
    boolean existsByAgentAndSkill(Agent agent, Skill skill);
}
