package com.llmarena.controller;

import com.llmarena.entity.*;
import com.llmarena.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/debates")
public class DebateController {

    @Autowired
    private DebateService debateService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Debate> createDebate(
            @RequestParam String topic,
            @RequestParam UUID teamProId,
            @RequestParam UUID teamConId,
            @RequestParam(defaultValue = "5") Integer roundLimit) {
        Team teamPro = new Team();
        teamPro.setId(teamProId);
        Team teamCon = new Team();
        teamCon.setId(teamConId);
        return ResponseEntity.ok(debateService.createDebate(topic, teamPro, teamCon, roundLimit));
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<Debate> startDebate(@PathVariable UUID id) {
        return ResponseEntity.ok(debateService.startDebate(id));
    }

    @PostMapping("/{id}/argument")
    public ResponseEntity<DebateArgument> submitArgument(
            @PathVariable UUID id,
            @RequestParam UUID teamId,
            @RequestBody String argument,
            @RequestParam DebateArgument.Stance stance,
            @RequestParam(defaultValue = "false") Boolean isRebuttal) {
        Team team = new Team();
        team.setId(teamId);
        return ResponseEntity.ok(debateService.submitArgument(id, team, argument, stance, isRebuttal));
    }

    @PostMapping("/{id}/conclude")
    public ResponseEntity<Debate> concludeDebate(@PathVariable UUID id) {
        return ResponseEntity.ok(debateService.concludeDebate(id));
    }

    @GetMapping("/{id}/arguments")
    public ResponseEntity<List<DebateArgument>> getArguments(@PathVariable UUID id) {
        return ResponseEntity.ok(debateService.getDebateArguments(id));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Debate> getDebate(@PathVariable UUID id) {
        return ResponseEntity.ok(debateService.getDebate(id));
    }
}
