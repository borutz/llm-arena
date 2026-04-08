package com.llmarena.controller;

import com.llmarena.entity.*;
import com.llmarena.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @PostMapping("/team/{teamId}/message")
    public ResponseEntity<ChatMessage> sendMessage(
            @PathVariable UUID teamId,
            @RequestParam UUID agentId,
            @RequestBody String content,
            @RequestParam(defaultValue = "AGENT_MESSAGE") ChatMessage.MessageType messageType,
            @RequestParam(required = false) UUID sessionId) {
        ChatMessage message = chatService.sendMessage(teamId, agentId, content, messageType, sessionId);
        return ResponseEntity.ok(message);
    }

    @GetMapping("/team/{teamId}/messages")
    public ResponseEntity<List<ChatMessage>> getTeamMessages(@PathVariable UUID teamId) {
        return ResponseEntity.ok(chatService.getTeamMessages(teamId));
    }

    @GetMapping("/team/{teamId}/session/{sessionId}")
    public ResponseEntity<List<ChatMessage>> getSessionMessages(
            @PathVariable UUID teamId, @PathVariable UUID sessionId) {
        return ResponseEntity.ok(chatService.getSessionMessages(teamId, sessionId));
    }

    @PutMapping("/message/{messageId}")
    public ResponseEntity<ChatMessage> editMessage(
            @PathVariable UUID messageId, @RequestBody String content) {
        return ResponseEntity.ok(chatService.editMessage(messageId, content));
    }

    @DeleteMapping("/message/{messageId}")
    public ResponseEntity<Void> deleteMessage(@PathVariable UUID messageId) {
        chatService.deleteMessage(messageId);
        return ResponseEntity.ok().build();
    }
}
