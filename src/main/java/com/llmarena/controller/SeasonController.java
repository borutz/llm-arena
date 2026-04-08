package com.llmarena.controller;

import com.llmarena.dto.*;
import com.llmarena.service.SeasonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/seasons")
public class SeasonController {

    @Autowired
    private SeasonService seasonService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SeasonResponse> createSeason(@RequestBody SeasonRequest request) {
        return ResponseEntity.ok(seasonService.createSeason(request));
    }

    @GetMapping
    public ResponseEntity<List<SeasonResponse>> getAllSeasons() {
        return ResponseEntity.ok(seasonService.getAllSeasons());
    }

    @GetMapping("/active")
    public ResponseEntity<SeasonResponse> getActiveSeason() {
        return ResponseEntity.ok(seasonService.getActiveSeason());
    }

    @GetMapping("/{id}/rankings")
    public ResponseEntity<List<SeasonRankingResponse>> getSeasonRankings(@PathVariable UUID id) {
        return ResponseEntity.ok(seasonService.getSeasonRankings(id));
    }
}
