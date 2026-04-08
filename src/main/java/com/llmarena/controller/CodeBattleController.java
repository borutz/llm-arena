package com.llmarena.controller;

import com.llmarena.entity.*;
import com.llmarena.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/battles")
public class CodeBattleController {

    @Autowired
    private CodeBattleService codeBattleService;

    @PostMapping
    public ResponseEntity<CodeBattle> createBattle(
            @RequestParam String title,
            @RequestParam UUID team1Id,
            @RequestParam UUID team2Id,
            @RequestBody String problemStatement,
            @RequestParam(defaultValue = "60") Integer timeLimit,
            @RequestParam(defaultValue = "python") String language) {
        Team team1 = new Team();
        team1.setId(team1Id);
        Team team2 = new Team();
        team2.setId(team2Id);
        return ResponseEntity.ok(codeBattleService.createBattle(title, team1, team2, problemStatement, "", timeLimit, language));
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<CodeBattle> startBattle(@PathVariable UUID id) {
        return ResponseEntity.ok(codeBattleService.startBattle(id));
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<CodeSubmission> submitCode(
            @PathVariable UUID id,
            @RequestParam UUID teamId,
            @RequestBody String code,
            @RequestParam(defaultValue = "python") String language) {
        Team team = new Team();
        team.setId(teamId);
        return ResponseEntity.ok(codeBattleService.submitCode(id, team, code, language));
    }

    @PostMapping("/{id}/conclude")
    public ResponseEntity<CodeBattle> concludeBattle(@PathVariable UUID id) {
        return ResponseEntity.ok(codeBattleService.concludeBattle(id));
    }

    @GetMapping("/{id}/submissions")
    public ResponseEntity<List<CodeSubmission>> getSubmissions(@PathVariable UUID id) {
        return ResponseEntity.ok(codeBattleService.getBattleSubmissions(id));
    }
}
