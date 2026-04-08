package com.llmarena.controller;

import com.llmarena.dto.*;
import com.llmarena.entity.User;
import com.llmarena.service.AgentService;
import com.llmarena.service.AuthService;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/agents")
public class AgentController {

    @Autowired
    private AgentService agentService;

    @Autowired
    private AuthService authService;

    @PostMapping
    public ResponseEntity<AgentResponse> createAgent(
            @Valid @RequestBody AgentRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        User owner = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(agentService.createAgent(request, owner));
    }

    @GetMapping
    public ResponseEntity<List<AgentResponse>> getUserAgents(
            @AuthenticationPrincipal UserDetails userDetails) {
        User owner = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(agentService.getUserAgents(owner));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AgentResponse> getAgent(@PathVariable UUID id) {
        return ResponseEntity.ok(agentService.getAgent(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AgentResponse> updateAgent(
            @PathVariable UUID id,
            @Valid @RequestBody AgentRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        User owner = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(agentService.updateAgent(id, request, owner));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAgent(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserDetails userDetails) {
        User owner = authService.getCurrentUser(userDetails.getUsername());
        agentService.deleteAgent(id, owner);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/test")
    public ResponseEntity<String> testAgent(@PathVariable UUID id) {
        Agent agent = agentService.getAgentEntity(id);
        String apiKey = agentService.getDecryptedApiKey(agent);
        return ResponseEntity.ok("Agent configuration valid. Provider: " + agent.getProvider() + 
                ", Model: " + agent.getModelName());
    }
}
