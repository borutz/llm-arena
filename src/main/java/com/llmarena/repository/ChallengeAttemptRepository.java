package com.llmarena.repository;

import com.llmarena.entity.ChallengeAttempt;
import com.llmarena.entity.Team;
import com.llmarena.entity.Challenge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ChallengeAttemptRepository extends JpaRepository<ChallengeAttempt, UUID> {
    List<ChallengeAttempt> findByTeam(Team team);
    List<ChallengeAttempt> findByChallenge(Challenge challenge);
    List<ChallengeAttempt> findByTeamAndStatus(Team team, ChallengeAttempt.AttemptStatus status);
    
    @Query("SELECT ca FROM ChallengeAttempt ca WHERE ca.team.id = :teamId AND ca.challenge.id = :challengeId AND ca.status = 'IN_PROGRESS'")
    Optional<ChallengeAttempt> findActiveAttempt(@Param("teamId") UUID teamId, @Param("challengeId") UUID challengeId);
    
    @Query("SELECT ca FROM ChallengeAttempt ca WHERE ca.team.id = :teamId ORDER BY ca.startedAt DESC")
    List<ChallengeAttempt> findByTeamIdOrderByStartedAtDesc(@Param("teamId") UUID teamId);
}
