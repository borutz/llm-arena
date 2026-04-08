package com.llmarena.controller;

import com.llmarena.entity.*;
import com.llmarena.service.AchievementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/achievements")
public class AchievementController {

    @Autowired
    private AchievementService achievementService;

    @GetMapping
    public ResponseEntity<List<Achievement>> getAllAchievements() {
        return ResponseEntity.ok(achievementService.getAllAchievements());
    }

    @GetMapping("/agent/{agentId}")
    public ResponseEntity<List<Achievement>> getAgentAchievements(@PathVariable UUID agentId) {
        Agent agent = new Agent();
        agent.setId(agentId);
        return ResponseEntity.ok(achievementService.getAgentAchievements(agent));
    }
}
