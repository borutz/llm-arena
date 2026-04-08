package com.llmarena.service;

import com.llmarena.entity.CodeBattle;
import com.llmarena.entity.CodeSubmission;
import com.llmarena.repository.CodeBattleRepository;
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
class CodeBattleServiceTest {

    @Mock
    private CodeBattleRepository codeBattleRepository;

    @InjectMocks
    private CodeBattleService codeBattleService;

    private CodeBattle codeBattle;
    private UUID battleId;

    @BeforeEach
    void setUp() {
        battleId = UUID.randomUUID();
        codeBattle = CodeBattle.builder()
                .id(battleId)
                .title("Sorting Algorithm Challenge")
                .description("Implement the fastest sorting algorithm")
                .language("python")
                .testCases("[\"test1\", \"test2\"]")
                .timeLimit(30)
                .status(CodeBattle.CodeBattleStatus.SCHEDULED)
                .startTime(LocalDateTime.now().plusHours(1))
                .endTime(LocalDateTime.now().plusHours(2))
                .build();
    }

    @Test
    void createCodeBattle_ShouldReturnCreatedBattle() {
        when(codeBattleRepository.save(any(CodeBattle.class))).thenReturn(codeBattle);
        CodeBattle result = codeBattleService.createCodeBattle(codeBattle);
        assertNotNull(result);
        assertEquals("Sorting Algorithm Challenge", result.getTitle());
        verify(codeBattleRepository, times(1)).save(any(CodeBattle.class));
    }

    @Test
    void getCodeBattleById_ShouldReturnBattle() {
        when(codeBattleRepository.findById(battleId)).thenReturn(Optional.of(codeBattle));
        Optional<CodeBattle> result = codeBattleService.getCodeBattleById(battleId);
        assertTrue(result.isPresent());
        assertEquals(battleId, result.get().getId());
    }

    @Test
    void getScheduledBattles_ShouldReturnScheduledList() {
        when(codeBattleRepository.findByStatus(CodeBattle.CodeBattleStatus.SCHEDULED)).thenReturn(List.of(codeBattle));
        List<CodeBattle> result = codeBattleService.getScheduledBattles();
        assertEquals(1, result.size());
    }

    @Test
    void startBattle_ShouldUpdateStatus() {
        when(codeBattleRepository.findById(battleId)).thenReturn(Optional.of(codeBattle));
        when(codeBattleRepository.save(any(CodeBattle.class))).thenReturn(codeBattle);
        codeBattleService.startBattle(battleId);
        verify(codeBattleRepository, times(1)).save(any(CodeBattle.class));
    }

    @Test
    void submitSolution_ShouldEvaluateAndSave() {
        CodeSubmission submission = CodeSubmission.builder()
                .id(UUID.randomUUID())
                .code("def sort(arr): return sorted(arr)")
                .passed(true)
                .executionTimeMs(150L)
                .build();
        when(codeBattleRepository.save(any(CodeSubmission.class))).thenReturn(submission);
        CodeSubmission result = codeBattleService.submitSolution(battleId, submission);
        assertNotNull(result);
        assertTrue(result.isPassed());
    }
}
