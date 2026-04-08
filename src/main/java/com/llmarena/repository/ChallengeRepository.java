package com.llmarena.repository;

import com.llmarena.entity.Challenge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface ChallengeRepository extends JpaRepository<Challenge, UUID> {
    List<Challenge> findByStatus(Challenge.ChallengeStatus status);
    List<Challenge> findByDifficulty(Challenge.Difficulty difficulty);
    List<Challenge> findByCategory(Challenge.Category category);
    
    @Query("SELECT c FROM Challenge c WHERE c.status = 'ACTIVE' AND :capability MEMBER OF c.requiredCapabilities")
    List<Challenge> findActiveByRequiredCapability(@Param("capability") String capability);
    
    @Query("SELECT c FROM Challenge c WHERE c.status = 'ACTIVE' ORDER BY c.pointValue DESC")
    List<Challenge> findActiveOrderByPoints();
}
