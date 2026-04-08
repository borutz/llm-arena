package com.llmarena.service;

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
public class TournamentService {

    @Autowired
    private TournamentRepository tournamentRepository;

    @Autowired
    private TournamentBracketRepository bracketRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Transactional
    public Tournament createTournament(String name, String description, Tournament.TournamentFormat format) {
        Tournament tournament = Tournament.builder()
                .name(name)
                .description(description)
                .format(format)
                .status(Tournament.TournamentStatus.REGISTRATION)
                .build();

        return tournamentRepository.save(tournament);
    }

    @Transactional
    public void registerTeam(UUID tournamentId, Team team) {
        Tournament tournament = tournamentRepository.findById(tournamentId)
                .orElseThrow(() -> new ResourceNotFoundException("Tournament not found"));

        if (tournament.getStatus() != Tournament.TournamentStatus.REGISTRATION) {
            throw new BadRequestException("Tournament is not accepting registrations");
        }

        if (tournament.getTeams().size() >= getMaxTeams(formatToInt(tournament.getFormat()))) {
            throw new BadRequestException("Tournament is full");
        }

        tournament.getTeams().add(team);
        tournamentRepository.save(tournament);
    }

    @Transactional
    public void startTournament(UUID tournamentId) {
        Tournament tournament = tournamentRepository.findById(tournamentId)
                .orElseThrow(() -> new ResourceNotFoundException("Tournament not found"));

        if (tournament.getTeams().size() < 2) {
            throw new BadRequestException("Need at least 2 teams to start");
        }

        tournament.setStatus(Tournament.TournamentStatus.ACTIVE);
        tournament.setStartDate(LocalDateTime.now());
        tournamentRepository.save(tournament);

        generateBracket(tournament);
    }

    private void generateBracket(Tournament tournament) {
        List<Team> teams = new ArrayList<>(tournament.getTeams());
        Collections.shuffle(teams);

        int numRounds = (int) Math.ceil(Math.log(teams.size()) / Math.log(2));
        int matches = teams.size() / 2;

        int round = 1;
        int match = 1;

        for (int i = 0; i < teams.size(); i += 2) {
            if (i + 1 < teams.size()) {
                TournamentBracket bracket = TournamentBracket.builder()
                        .tournament(tournament)
                        .roundNumber(round)
                        .matchNumber(match++)
                        .team1(teams.get(i))
                        .team2(teams.get(i + 1))
                        .status(TournamentBracket.BracketStatus.SCHEDULED)
                        .build();
                bracketRepository.save(bracket);
            }
        }
    }

    @Transactional
    public void reportMatchResult(UUID bracketId, Team winner, int team1Score, int team2Score) {
        TournamentBracket bracket = bracketRepository.findById(bracketId)
                .orElseThrow(() -> new ResourceNotFoundException("Bracket not found"));

        bracket.setWinner(winner);
        bracket.setTeam1Score(team1Score);
        bracket.setTeam2Score(team2Score);
        bracket.setStatus(TournamentBracket.BracketStatus.COMPLETED);
        bracket.setCompletedAt(LocalDateTime.now());

        bracketRepository.save(bracket);

        advanceWinner(bracket);
    }

    private void advanceWinner(TournamentBracket bracket) {
        Tournament tournament = bracket.getTournament();
        int nextRound = bracket.getRoundNumber() + 1;
        int nextMatch = (bracket.getMatchNumber() + 1) / 2;

        List<TournamentBracket> nextRoundBrackets = bracketRepository
                .findByTournamentIdAndRoundNumberOrderByMatchNumberAsc(tournament.getId(), nextRound);

        if (nextRoundBrackets.isEmpty()) {
            tournament.setStatus(Tournament.TournamentStatus.COMPLETED);
            tournament.setEndDate(LocalDateTime.now());
            tournamentRepository.save(tournament);
            return;
        }

        TournamentBracket nextBracket = nextRoundBrackets.stream()
                .filter(b -> b.getMatchNumber() == nextMatch)
                .findFirst()
                .orElse(null);

        if (nextBracket != null) {
            if (nextBracket.getTeam1() == null) {
                nextBracket.setTeam1(bracket.getWinner());
            } else {
                nextBracket.setTeam2(bracket.getWinner());
            }
            bracketRepository.save(nextBracket);
        }
    }

    public List<TournamentBracket> getBracket(UUID tournamentId) {
        Tournament tournament = tournamentRepository.findById(tournamentId)
                .orElseThrow(() -> new ResourceNotFoundException("Tournament not found"));
        return bracketRepository.findByTournamentOrderByRoundNumberAscMatchNumberAsc(tournament);
    }

    public Tournament getTournament(UUID id) {
        return tournamentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tournament not found"));
    }

    private int getMaxTeams(Tournament.TournamentFormat format) {
        switch (format) {
            case ROUND_ROBIN: return 20;
            case BRACKET: return 64;
            case SWISS: return 32;
            default: return 16;
        }
    }

    private int formatToInt(Tournament.TournamentFormat format) {
        return format == Tournament.TournamentFormat.BRACKET ? 64 : 16;
    }
}
