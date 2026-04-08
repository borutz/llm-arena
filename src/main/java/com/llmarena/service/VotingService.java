package com.llmarena.service;

import com.llmarena.entity.*;
import com.llmarena.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class VotingService {

    @Autowired
    private LlmVoteRepository voteRepository;

    @Autowired
    private AgentRepository agentRepository;

    @Transactional
    public UUID createVotingSession(Challenge challenge) {
        UUID sessionId = UUID.randomUUID();
        return sessionId;
    }

    @Transactional
    public LlmVote castVote(UUID sessionId, Agent voterAgent, UUID votedAgentId,
            Integer voteScore, String reasoning) {
        LlmVote vote = LlmVote.builder()
                .votingSessionId(sessionId)
                .voterAgent(voterAgent)
                .votedAgentId(votedAgentId)
                .voteScore(voteScore)
                .reasoning(reasoning)
                .build();
        return voteRepository.save(vote);
    }

    @Transactional
    public Map<UUID, Integer> finalizeVoting(UUID sessionId) {
        List<LlmVote> votes = voteRepository.findByVotingSessionId(sessionId);
        
        Map<UUID, Integer> results = new HashMap<>();
        for (LlmVote vote : votes) {
            results.merge(vote.getVotedAgentId(), vote.getVoteScore(), Integer::sum);
        }

        for (LlmVote vote : votes) {
            vote.setIsFinal(true);
            voteRepository.save(vote);
        }

        return results;
    }

    public Map<UUID, Integer> getVotingResults(UUID sessionId) {
        List<LlmVote> votes = voteRepository.findByVotingSessionId(sessionId);
        
        Map<UUID, Integer> results = new HashMap<>();
        for (LlmVote vote : votes) {
            if (Boolean.TRUE.equals(vote.getIsFinal())) {
                results.merge(vote.getVotedAgentId(), vote.getVoteScore(), Integer::sum);
            }
        }
        return results;
    }

    public UUID getWinner(UUID sessionId) {
        Map<UUID, Integer> results = getVotingResults(sessionId);
        return results.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }
}
