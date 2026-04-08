package com.llmarena.repository;

import com.llmarena.entity.Team;
import com.llmarena.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface TeamRepository extends JpaRepository<Team, UUID> {
    List<Team> findByCreatedBy(User user);
    List<Team> findByStatus(Team.TeamStatus status);
    
    @Query("SELECT t FROM Team t WHERE t.status = 'RECRUITING' AND SIZE(t.members) < t.maxMembers")
    List<Team> findAvailableTeams();
    
    @Query("SELECT t FROM Team t JOIN t.members m WHERE m.agent.id = :agentId")
    List<Team> findByMemberAgentId(@Param("agentId") UUID agentId);
}
