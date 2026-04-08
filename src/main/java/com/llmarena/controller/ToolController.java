package com.llmarena.controller;

import com.llmarena.entity.*;
import com.llmarena.service.ToolUseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/tools")
public class ToolController {

    @Autowired
    private ToolUseService toolUseService;

    @PostMapping("/register")
    public ResponseEntity<AgentTool> registerTool(
            @RequestParam UUID agentId,
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam AgentTool.ToolType toolType,
            @RequestParam(required = false) String config) {
        Agent agent = new Agent();
        agent.setId(agentId);
        return ResponseEntity.ok(toolUseService.registerTool(agent, name, description, toolType, config));
    }

    @GetMapping("/agent/{agentId}")
    public ResponseEntity<List<AgentTool>> getAgentTools(@PathVariable UUID agentId) {
        Agent agent = new Agent();
        agent.setId(agentId);
        return ResponseEntity.ok(toolUseService.getAgentTools(agent));
    }

    @PostMapping("/{toolId}/execute")
    public ResponseEntity<ToolUseService.ToolResult> executeTool(
            @PathVariable UUID toolId, @RequestBody String input) {
        AgentTool tool = new AgentTool();
        tool.setId(toolId);
        return ResponseEntity.ok(toolUseService.executeTool(tool, input));
    }

    @PostMapping("/{toolId}/disable")
    public ResponseEntity<Void> disableTool(@PathVariable UUID toolId) {
        toolUseService.disableTool(toolId);
        return ResponseEntity.ok().build();
    }
}
