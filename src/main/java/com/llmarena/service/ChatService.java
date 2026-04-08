package com.llmarena.service;

import com.llmarena.entity.*;
import com.llmarena.exception.*;
import com.llmarena.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ChatService {

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private AgentRepository agentRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Transactional
    public ChatMessage sendMessage(UUID teamId, UUID agentId, String content, 
            ChatMessage.MessageType messageType, UUID sessionId) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found"));

        Agent agent = agentId != null ? agentRepository.findById(agentId).orElse(null) : null;

        ChatMessage message = ChatMessage.builder()
                .team(team)
                .agent(agent)
                .content(content)
                .messageType(messageType)
                .sessionId(sessionId)
                .build();

        message = chatMessageRepository.save(message);

        messagingTemplate.convertAndSend("/topic/team/" + teamId, message);

        return message;
    }

    public List<ChatMessage> getTeamMessages(UUID teamId) {
        return chatMessageRepository.findByTeamIdOrderByCreatedAtDesc(teamId);
    }

    public List<ChatMessage> getSessionMessages(UUID teamId, UUID sessionId) {
        return chatMessageRepository.findByTeamIdAndSessionId(teamId, sessionId);
    }

    @Transactional
    public ChatMessage editMessage(UUID messageId, String newContent) {
        ChatMessage message = chatMessageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found"));

        message.setContent(newContent);
        message.setIsEdited(true);

        message = chatMessageRepository.save(message);

        messagingTemplate.convertAndSend("/topic/team/" + message.getTeam().getId(), message);

        return message;
    }

    @Transactional
    public void deleteMessage(UUID messageId) {
        ChatMessage message = chatMessageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found"));

        message.setIsDeleted(true);
        chatMessageRepository.save(message);

        messagingTemplate.convertAndSend("/topic/team/" + message.getTeam().getId(), message);
    }
}
