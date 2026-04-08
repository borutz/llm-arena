package com.llmarena.controller;

import com.llmarena.dto.LeaderboardEntry;
import com.llmarena.entity.Agent;
import com.llmarena.service.LeaderboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/leaderboard")
public class LeaderboardController {

    @Autowired
    private LeaderboardService leaderboardService;

    @GetMapping
    public ResponseEntity<List<LeaderboardEntry>> getLeaderboard() {
        return ResponseEntity.ok(leaderboardService.getLeaderboard());
    }

    @GetMapping("/provider/{provider}")
    public ResponseEntity<List<LeaderboardEntry>> getLeaderboardByProvider(
            @PathVariable Agent.LlmProvider provider) {
        return ResponseEntity.ok(leaderboardService.getLeaderboardByProvider(provider));
    }
}
