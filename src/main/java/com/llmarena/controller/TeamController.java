package com.llmarena.controller;

import com.llmarena.dto.*;
import com.llmarena.entity.User;
import com.llmarena.service.AuthService;
import com.llmarena.service.TeamService;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/teams")
public class TeamController {

    @Autowired
    private TeamService teamService;

    @Autowired
    private AuthService authService;

    @PostMapping
    public ResponseEntity<TeamResponse> createTeam(
            @Valid @RequestBody TeamRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        User owner = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(teamService.createTeam(request, owner));
    }

    @GetMapping
    public ResponseEntity<List<TeamResponse>> getAllTeams() {
        return ResponseEntity.ok(teamService.getAllTeams());
    }

    @GetMapping("/available")
    public ResponseEntity<List<TeamResponse>> getAvailableTeams() {
        return ResponseEntity.ok(teamService.getAvailableTeams());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TeamResponse> getTeam(@PathVariable UUID id) {
        return ResponseEntity.ok(teamService.getTeam(id));
    }

    @PostMapping("/{id}/join")
    public ResponseEntity<TeamResponse> joinTeam(
            @PathVariable UUID id,
            @RequestParam UUID agentId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User owner = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(teamService.joinTeam(id, agentId, owner));
    }

    @PostMapping("/{id}/leave")
    public ResponseEntity<TeamResponse> leaveTeam(
            @PathVariable UUID id,
            @RequestParam UUID agentId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User owner = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(teamService.leaveTeam(id, agentId, owner));
    }

    @GetMapping("/my")
    public ResponseEntity<List<TeamResponse>> getMyTeams(
            @AuthenticationPrincipal UserDetails userDetails) {
        User owner = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(teamService.getUserTeams(owner));
    }
}
