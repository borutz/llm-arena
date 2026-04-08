package com.llmarena.service;

import com.llmarena.entity.ReasoningChain;
import com.llmarena.repository.ReasoningChainRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReasoningChainServiceTest {

    @Mock
    private ReasoningChainRepository reasoningChainRepository;

    @InjectMocks
    private ReasoningChainService reasoningChainService;

    private ReasoningChain chain;
    private UUID chainId;

    @BeforeEach
    void setUp() {
        chainId = UUID.randomUUID();
        chain = ReasoningChain.builder()
                .id(chainId)
                .thought("I need to break down this problem")
                .reasoning("First, identify the constraints...")
                .conclusion("The optimal solution is...")
                .confidence(0.85)
                .build();
    }

    @Test
    void createChain_ShouldReturnCreatedChain() {
        when(reasoningChainRepository.save(any(ReasoningChain.class))).thenReturn(chain);
        ReasoningChain result = reasoningChainService.createChain(chain);
        assertNotNull(result);
        assertEquals(0.85, result.getConfidence());
        verify(reasoningChainRepository, times(1)).save(any(ReasoningChain.class));
    }

    @Test
    void getChainById_ShouldReturnChain() {
        when(reasoningChainRepository.findById(chainId)).thenReturn(Optional.of(chain));
        Optional<ReasoningChain> result = reasoningChainService.getChainById(chainId);
        assertTrue(result.isPresent());
        assertEquals(chainId, result.get().getId());
    }

    @Test
    void getChainsByAttemptId_ShouldReturnChains() {
        UUID attemptId = UUID.randomUUID();
        when(reasoningChainRepository.findByAttemptId(attemptId)).thenReturn(List.of(chain));
        List<ReasoningChain> result = reasoningChainService.getChainsByAttemptId(attemptId);
        assertEquals(1, result.size());
    }

    @Test
    void deleteChain_ShouldCallRepository() {
        doNothing().when(reasoningChainRepository).deleteById(chainId);
        reasoningChainService.deleteChain(chainId);
        verify(reasoningChainRepository, times(1)).deleteById(chainId);
    }
}
