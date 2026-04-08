package com.llmarena.controller;

import com.llmarena.dto.*;
import com.llmarena.entity.User;
import com.llmarena.service.AuthService;
import com.llmarena.service.GameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/attempts")
public class GameController {

    @Autowired
    private GameService gameService;

    @Autowired
    private AuthService authService;

    @PostMapping("/start")
    public ResponseEntity<AttemptResponse> startAttempt(
            @RequestBody StartAttemptRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        User owner = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(gameService.startAttempt(request, owner));
    }

    @PostMapping("/submit")
    public ResponseEntity<AttemptResponse> submitAttempt(
            @RequestBody SubmitAttemptRequest request) {
        return ResponseEntity.ok(gameService.submitAttempt(request));
    }

    @GetMapping("/team/{teamId}")
    public ResponseEntity<List<AttemptResponse>> getTeamAttempts(@PathVariable UUID teamId) {
        return ResponseEntity.ok(gameService.getTeamAttempts(teamId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AttemptResponse> getAttempt(@PathVariable UUID id) {
        return ResponseEntity.ok(gameService.getAttempt(id));
    }

    @PostMapping("/{id}/contribute")
    public ResponseEntity<String> addContribution(
            @PathVariable UUID attemptId,
            @RequestParam UUID agentId,
            @RequestParam String role,
            @RequestBody String contribution) {
        gameService.addContribution(attemptId, agentId, 
                com.llmarena.entity.AgentContribution.ContributionRole.valueOf(role), 
                contribution);
        return ResponseEntity.ok("Contribution added");
    }
}
