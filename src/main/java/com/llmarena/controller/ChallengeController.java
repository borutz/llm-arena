package com.llmarena.controller;

import com.llmarena.dto.*;
import com.llmarena.entity.Challenge;
import com.llmarena.service.ChallengeService;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/challenges")
public class ChallengeController {

    @Autowired
    private ChallengeService challengeService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ChallengeResponse> createChallenge(
            @Valid @RequestBody ChallengeRequest request) {
        return ResponseEntity.ok(challengeService.createChallenge(request));
    }

    @GetMapping
    public ResponseEntity<List<ChallengeResponse>> getAllChallenges() {
        return ResponseEntity.ok(challengeService.getAllChallenges());
    }

    @GetMapping("/active")
    public ResponseEntity<List<ChallengeResponse>> getActiveChallenges() {
        return ResponseEntity.ok(challengeService.getActiveChallenges());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChallengeResponse> getChallenge(@PathVariable UUID id) {
        return ResponseEntity.ok(challengeService.getChallenge(id));
    }

    @GetMapping("/difficulty/{difficulty}")
    public ResponseEntity<List<ChallengeResponse>> getChallengesByDifficulty(
            @PathVariable Challenge.Difficulty difficulty) {
        return ResponseEntity.ok(challengeService.getChallengesByDifficulty(difficulty));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<ChallengeResponse>> getChallengesByCategory(
            @PathVariable Challenge.Category category) {
        return ResponseEntity.ok(challengeService.getChallengesByCategory(category));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ChallengeResponse> updateChallenge(
            @PathVariable UUID id,
            @Valid @RequestBody ChallengeRequest request) {
        return ResponseEntity.ok(challengeService.updateChallenge(id, request));
    }
}
