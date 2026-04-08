package com.llmarena.service;

import com.llmarena.dto.AgentRequest;
import com.llmarena.dto.AgentResponse;
import com.llmarena.entity.Agent;
import com.llmarena.entity.User;
import com.llmarena.exception.BadRequestException;
import com.llmarena.exception.ResourceNotFoundException;
import com.llmarena.repository.AgentRepository;
import com.llmarena.util.EncryptionUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AgentService {

    @Autowired
    private AgentRepository agentRepository;

    @Autowired
    private EncryptionUtil encryptionUtil;

    @Transactional
    public AgentResponse createAgent(AgentRequest request, User owner) {
        String encryptedApiKey = encryptionUtil.encrypt(request.getApiKey());

        Agent agent = Agent.builder()
                .name(request.getName())
                .provider(request.getProvider())
                .apiKey(encryptedApiKey)
                .baseUrl(request.getBaseUrl())
                .modelName(request.getModelName())
                .capabilities(request.getCapabilities())
                .totalScore(0L)
                .successRate(0.0)
                .status(Agent.AgentStatus.ACTIVE)
                .owner(owner)
                .build();

        agent = agentRepository.save(agent);
        return mapToResponse(agent);
    }

    public List<AgentResponse> getUserAgents(User owner) {
        return agentRepository.findByOwnerId(owner.getId()).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public AgentResponse getAgent(UUID id) {
        Agent agent = agentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found"));
        return mapToResponse(agent);
    }

    @Transactional
    public AgentResponse updateAgent(UUID id, AgentRequest request, User owner) {
        Agent agent = agentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found"));

        if (!agent.getOwner().getId().equals(owner.getId())) {
            throw new BadRequestException("You don't own this agent");
        }

        agent.setName(request.getName());
        agent.setProvider(request.getProvider());
        agent.setApiKey(encryptionUtil.encrypt(request.getApiKey()));
        agent.setBaseUrl(request.getBaseUrl());
        agent.setModelName(request.getModelName());
        agent.setCapabilities(request.getCapabilities());

        agent = agentRepository.save(agent);
        return mapToResponse(agent);
    }

    @Transactional
    public void deleteAgent(UUID id, User owner) {
        Agent agent = agentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found"));

        if (!agent.getOwner().getId().equals(owner.getId())) {
            throw new BadRequestException("You don't own this agent");
        }

        agentRepository.delete(agent);
    }

    public String getDecryptedApiKey(Agent agent) {
        return encryptionUtil.decrypt(agent.getApiKey());
    }

    public Agent getAgentEntity(UUID id) {
        return agentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found"));
    }

    private AgentResponse mapToResponse(Agent agent) {
        return AgentResponse.builder()
                .id(agent.getId())
                .name(agent.getName())
                .provider(agent.getProvider())
                .baseUrl(agent.getBaseUrl())
                .modelName(agent.getModelName())
                .capabilities(agent.getCapabilities())
                .totalScore(agent.getTotalScore())
                .successRate(agent.getSuccessRate())
                .status(agent.getStatus())
                .createdAt(agent.getCreatedAt())
                .build();
    }
}
