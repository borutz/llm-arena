package com.llmarena.controller;

import com.llmarena.entity.*;
import com.llmarena.service.SkillTreeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/skills")
public class SkillTreeController {

    @Autowired
    private SkillTreeService skillTreeService;

    @GetMapping
    public ResponseEntity<List<Skill>> getAllSkills() {
        return ResponseEntity.ok(skillTreeService.getAllSkills());
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<Skill>> getSkillsByType(@PathVariable String type) {
        return ResponseEntity.ok(skillTreeService.getSkillsByType(type));
    }

    @GetMapping("/agent/{agentId}")
    public ResponseEntity<List<AgentSkill>> getAgentSkills(@PathVariable UUID agentId) {
        Agent agent = new Agent();
        agent.setId(agentId);
        return ResponseEntity.ok(skillTreeService.getAgentSkills(agent));
    }

    @PostMapping("/agent/{agentId}/upgrade/{skillId}")
    public ResponseEntity<AgentSkill> upgradeSkill(
            @PathVariable UUID agentId, @PathVariable UUID skillId) {
        Agent agent = new Agent();
        agent.setId(agentId);
        return ResponseEntity.ok(skillTreeService.upgradeSkill(agent, skillId));
    }
}
