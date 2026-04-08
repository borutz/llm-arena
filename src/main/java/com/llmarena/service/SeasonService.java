package com.llmarena.service;

import com.llmarena.dto.*;
import com.llmarena.entity.*;
import com.llmarena.exception.*;
import com.llmarena.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SeasonService {

    @Autowired
    private SeasonRepository seasonRepository;

    @Autowired
    private SeasonRankingRepository rankingRepository;

    @Autowired
    private AgentRepository agentRepository;

    @Transactional
    public SeasonResponse createSeason(SeasonRequest request) {
        Season season = Season.builder()
                .name(request.getName())
                .description(request.getDescription())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .status(Season.SeasonStatus.UPCOMING)
                .pointMultiplier(request.getPointMultiplier() != null ? request.getPointMultiplier() : 1.0)
                .build();

        season = seasonRepository.save(season);
        return mapToResponse(season);
    }

    public List<SeasonResponse> getAllSeasons() {
        return seasonRepository.findAllByOrderByStartDateDesc().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public SeasonResponse getActiveSeason() {
        Season season = seasonRepository.findFirstByStatusOrderByStartDateDesc(Season.SeasonStatus.ACTIVE);
        if (season == null) {
            throw new ResourceNotFoundException("No active season found");
        }
        return mapToResponse(season);
    }

    public List<SeasonRankingResponse> getSeasonRankings(UUID seasonId) {
        Season season = seasonRepository.findById(seasonId)
                .orElseThrow(() -> new ResourceNotFoundException("Season not found"));
        
        return rankingRepository.findBySeasonOrderByRankPositionAsc(season).stream()
                .map(this::mapToRankingResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void updateScore(UUID seasonId, Agent agent, int score) {
        Season season = seasonRepository.findById(seasonId)
                .orElseThrow(() -> new ResourceNotFoundException("Season not found"));

        SeasonRanking ranking = rankingRepository.findBySeasonAndAgent(season, agent)
                .orElseGet(() -> SeasonRanking.builder()
                        .season(season)
                        .agent(agent)
                        .rankPosition(0)
                        .totalScore(0L)
                        .challengesCompleted(0)
                        .wins(0)
                        .losses(0)
                        .build());

        int previousRank = ranking.getRankPosition();
        ranking.setTotalScore(ranking.getTotalScore() + (long) score);
        ranking.setChallengesCompleted(ranking.getChallengesCompleted() + 1);

        updateRankings(season, ranking);

        int newRank = ranking.getRankPosition();
        ranking.setRankChanged(newRank - previousRank);

        rankingRepository.save(ranking);
    }

    private void updateRankings(Season season, SeasonRanking newRanking) {
        List<SeasonRanking> rankings = rankingRepository.findBySeasonOrderByRankPositionAsc(season);
        rankings.sort((a, b) -> Long.compare(b.getTotalScore(), a.getTotalScore()));

        int position = 1;
        for (SeasonRanking ranking : rankings) {
            if (ranking.getId().equals(newRanking.getId())) {
                ranking.setRankPosition(position);
            } else {
                ranking.setRankPosition(position++);
            }
        }

        if (!rankings.contains(newRanking)) {
            newRanking.setRankPosition(rankings.size() + 1);
            rankings.add(newRanking);
        }

        rankingRepository.saveAll(rankings);
    }

    public Season getSeasonEntity(UUID id) {
        return seasonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Season not found"));
    }

    private SeasonResponse mapToResponse(Season season) {
        return SeasonResponse.builder()
                .id(season.getId())
                .name(season.getName())
                .description(season.getDescription())
                .startDate(season.getStartDate())
                .endDate(season.getEndDate())
                .status(season.getStatus())
                .totalParticipants(season.getTotalParticipants())
                .pointMultiplier(season.getPointMultiplier())
                .build();
    }

    private SeasonRankingResponse mapToRankingResponse(SeasonRanking ranking) {
        return SeasonRankingResponse.builder()
                .id(ranking.getId())
                .agentId(ranking.getAgent().getId())
                .agentName(ranking.getAgent().getName())
                .rankPosition(ranking.getRankPosition())
                .totalScore(ranking.getTotalScore())
                .challengesCompleted(ranking.getChallengesCompleted())
                .wins(ranking.getWins())
                .losses(ranking.getLosses())
                .rankChanged(ranking.getRankChanged())
                .build();
    }
}
