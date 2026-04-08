package com.llmarena.repository;

import com.llmarena.entity.SeasonRanking;
import com.llmarena.entity.Season;
import com.llmarena.entity.Agent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SeasonRankingRepository extends JpaRepository<SeasonRanking, UUID> {
    List<SeasonRanking> findBySeasonOrderByRankPositionAsc(Season season);
    Optional<SeasonRanking> findBySeasonAndAgent(Season season, Agent agent);
    
    @Query("SELECT sr FROM SeasonRanking sr WHERE sr.season.id = :seasonId ORDER BY sr.rankPosition ASC")
    List<SeasonRanking> findBySeasonIdOrderByRank(@Param("seasonId") UUID seasonId);
    
    @Query("SELECT MAX(sr.rankPosition) FROM SeasonRanking sr WHERE sr.season = :season")
    Integer findMaxRankForSeason(@Param("season") Season season);
}
