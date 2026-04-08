package com.llmarena.controller;

import com.llmarena.entity.*;
import com.llmarena.repository.*;
import com.llmarena.service.TournamentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/tournaments")
public class TournamentController {

    @Autowired
    private TournamentService tournamentService;

    @Autowired
    private TournamentRepository tournamentRepository;

    @Autowired
    private TeamRepository teamRepository;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TournamentResponse> createTournament(
            @RequestBody TournamentRequest request) {
        Tournament tournament = tournamentService.createTournament(
                request.getName(), request.getDescription(), request.getFormat());
        return ResponseEntity.ok(mapToResponse(tournament));
    }

    @GetMapping
    public ResponseEntity<List<TournamentResponse>> getAllTournaments() {
        return ResponseEntity.ok(tournamentRepository.findAll().stream()
                .map(this::mapToResponse)
                .toList());
    }

    @PostMapping("/{id}/register")
    public ResponseEntity<Void> registerTeam(@PathVariable UUID id, @RequestParam UUID teamId) {
        Team team = teamRepository.findById(teamId).orElseThrow();
        tournamentService.registerTeam(id, team);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/start")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> startTournament(@PathVariable UUID id) {
        tournamentService.startTournament(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/bracket")
    public ResponseEntity<List<BracketResponse>> getBracket(@PathVariable UUID id) {
        return ResponseEntity.ok(tournamentService.getBracket(id).stream()
                .map(this::mapBracketToResponse)
                .toList());
    }

    @PostMapping("/bracket/{bracketId}/result")
    public ResponseEntity<Void> reportResult(@PathVariable UUID bracketId,
            @RequestParam UUID winnerId, @RequestParam int team1Score, @RequestParam int team2Score) {
        Team winner = teamRepository.findById(winnerId).orElseThrow();
        tournamentService.reportMatchResult(bracketId, winner, team1Score, team2Score);
        return ResponseEntity.ok().build();
    }

    private TournamentResponse mapToResponse(Tournament t) {
        return TournamentResponse.builder()
                .id(t.getId())
                .name(t.getName())
                .description(t.getDescription())
                .format(t.getFormat())
                .status(t.getStatus())
                .startDate(t.getStartDate())
                .endDate(t.getEndDate())
                .build();
    }

    private BracketResponse mapBracketToResponse(TournamentBracket b) {
        return BracketResponse.builder()
                .id(b.getId())
                .roundNumber(b.getRoundNumber())
                .matchNumber(b.getMatchNumber())
                .team1Id(b.getTeam1() != null ? b.getTeam1().getId() : null)
                .team1Name(b.getTeam1() != null ? b.getTeam1().getName() : "TBD")
                .team2Id(b.getTeam2() != null ? b.getTeam2().getId() : null)
                .team2Name(b.getTeam2() != null ? b.getTeam2().getName() : "TBD")
                .winnerId(b.getWinner() != null ? b.getWinner().getId() : null)
                .team1Score(b.getTeam1Score())
                .team2Score(b.getTeam2Score())
                .status(b.getStatus())
                .build();
    }
}

@lombok.Data
class TournamentRequest {
    private String name;
    private String description;
    private Tournament.TournamentFormat format;
}

@lombok.Data
@lombok.Builder
@lombok.NoArgsConstructor
@lombok.AllArgsConstructor
class TournamentResponse {
    private UUID id;
    private String name;
    private String description;
    private Tournament.TournamentFormat format;
    private Tournament.TournamentStatus status;
    private java.time.LocalDateTime startDate;
    private java.time.LocalDateTime endDate;
}

@lombok.Data
@lombok.Builder
@lombok.NoArgsConstructor
@lombok.AllArgsConstructor
class BracketResponse {
    private UUID id;
    private Integer roundNumber;
    private Integer matchNumber;
    private UUID team1Id;
    private String team1Name;
    private UUID team2Id;
    private String team2Name;
    private UUID winnerId;
    private Integer team1Score;
    private Integer team2Score;
    private TournamentBracket.BracketStatus status;
}
