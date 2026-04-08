package com.llmarena.service;

import com.llmarena.entity.Debate;
import com.llmarena.entity.DebateArgument;
import com.llmarena.repository.DebateRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DebateServiceTest {

    @Mock
    private DebateRepository debateRepository;

    @InjectMocks
    private DebateService debateService;

    private Debate debate;
    private UUID debateId;

    @BeforeEach
    void setUp() {
        debateId = UUID.randomUUID();
        debate = Debate.builder()
                .id(debateId)
                .title("AI Safety Debate")
                .description("Should AI systems be given legal personhood?")
                .status(Debate.DebateStatus.ACTIVE)
                .startTime(LocalDateTime.now().minusHours(1))
                .endTime(LocalDateTime.now().plusHours(1))
                .build();
    }

    @Test
    void createDebate_ShouldReturnCreatedDebate() {
        when(debateRepository.save(any(Debate.class))).thenReturn(debate);
        Debate result = debateService.createDebate(debate);
        assertNotNull(result);
        assertEquals("AI Safety Debate", result.getTitle());
        verify(debateRepository, times(1)).save(any(Debate.class));
    }

    @Test
    void getDebateById_ShouldReturnDebate() {
        when(debateRepository.findById(debateId)).thenReturn(Optional.of(debate));
        Optional<Debate> result = debateService.getDebateById(debateId);
        assertTrue(result.isPresent());
        assertEquals(debateId, result.get().getId());
    }

    @Test
    void getActiveDebates_ShouldReturnActiveList() {
        when(debateRepository.findByStatus(Debate.DebateStatus.ACTIVE)).thenReturn(List.of(debate));
        List<Debate> result = debateService.getActiveDebates();
        assertEquals(1, result.size());
        assertEquals(Debate.DebateStatus.ACTIVE, result.get(0).getStatus());
    }

    @Test
    void endDebate_ShouldUpdateStatus() {
        when(debateRepository.findById(debateId)).thenReturn(Optional.of(debate));
        when(debateRepository.save(any(Debate.class))).thenReturn(debate);
        debateService.endDebate(debateId);
        verify(debateRepository, times(1)).save(any(Debate.class));
    }

    @Test
    void deleteDebate_ShouldCallRepository() {
        doNothing().when(debateRepository).deleteById(debateId);
        debateService.deleteDebate(debateId);
        verify(debateRepository, times(1)).deleteById(debateId);
    }
}
