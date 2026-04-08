package com.llmarena.service;

import com.llmarena.entity.LlmVote;
import com.llmarena.entity.Agent;
import com.llmarena.repository.LlmVoteRepository;
import com.llmarena.repository.AgentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VotingServiceTest {

    @Mock
    private LlmVoteRepository llmVoteRepository;

    @Mock
    private AgentRepository agentRepository;

    @InjectMocks
    private VotingService votingService;

    private LlmVote vote;
    private UUID voteId;
    private UUID sessionId;

    @BeforeEach
    void setUp() {
        voteId = UUID.randomUUID();
        sessionId = UUID.randomUUID();
        Agent voter = Agent.builder().id(UUID.randomUUID()).name("Voter").build();
        vote = LlmVote.builder()
                .id(voteId)
                .votingSessionId(sessionId)
                .voterAgent(voter)
                .votedAgentId(UUID.randomUUID())
                .voteScore(5)
                .reasoning("Good reasoning")
                .build();
    }

    @Test
    void castVote_ShouldReturnCreatedVote() {
        when(llmVoteRepository.save(any(LlmVote.class))).thenReturn(vote);
        Agent voter = vote.getVoterAgent();
        LlmVote result = votingService.castVote(sessionId, voter, vote.getVotedAgentId(), 5, "Good reasoning");
        assertNotNull(result);
        verify(llmVoteRepository, times(1)).save(any(LlmVote.class));
    }

    @Test
    void getVotingResults_ShouldReturnResults() {
        when(llmVoteRepository.findByVotingSessionId(sessionId)).thenReturn(List.of(vote));
        when(llmVoteRepository.save(any(LlmVote.class))).thenReturn(vote);
        Map<UUID, Integer> results = votingService.finalizeVoting(sessionId);
        assertFalse(results.isEmpty());
    }
}
