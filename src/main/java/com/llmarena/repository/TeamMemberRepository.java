package com.llmarena.repository;

import com.llmarena.entity.TeamMember;
import com.llmarena.entity.Agent;
import com.llmarena.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TeamMemberRepository extends JpaRepository<TeamMember, UUID> {
    Optional<TeamMember> findByTeamAndAgent(Team team, Agent agent);
    boolean existsByTeamAndAgent(Team team, Agent agent);
    long countByTeam(Team team);
}
