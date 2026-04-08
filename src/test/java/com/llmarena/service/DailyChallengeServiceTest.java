package com.llmarena.service;

import com.llmarena.entity.DailyChallenge;
import com.llmarena.repository.DailyChallengeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DailyChallengeServiceTest {

    @Mock
    private DailyChallengeRepository dailyChallengeRepository;

    @InjectMocks
    private DailyChallengeService dailyChallengeService;

    private DailyChallenge challenge;
    private UUID challengeId;

    @BeforeEach
    void setUp() {
        challengeId = UUID.randomUUID();
        challenge = DailyChallenge.builder()
                .id(challengeId)
                .title("Daily Logic Puzzle")
                .description("Solve the given logic puzzle")
                .difficulty(3)
                .pointsReward(100)
                .date(LocalDate.now())
                .build();
    }

    @Test
    void createDailyChallenge_ShouldReturnCreatedChallenge() {
        when(dailyChallengeRepository.save(any(DailyChallenge.class))).thenReturn(challenge);
        DailyChallenge result = dailyChallengeService.createDailyChallenge(challenge);
        assertNotNull(result);
        assertEquals("Daily Logic Puzzle", result.getTitle());
        verify(dailyChallengeRepository, times(1)).save(any(DailyChallenge.class));
    }

    @Test
    void getTodayChallenge_ShouldReturnTodaysChallenge() {
        when(dailyChallengeRepository.findByChallengeDate(LocalDate.now())).thenReturn(Optional.of(challenge));
        Optional<DailyChallenge> result = dailyChallengeRepository.findByChallengeDate(LocalDate.now());
        assertTrue(result.isPresent());
        assertEquals(LocalDate.now(), result.get().getChallengeDate());
    }

    @Test
    void getChallengeById_ShouldReturnChallenge() {
        when(dailyChallengeRepository.findById(challengeId)).thenReturn(Optional.of(challenge));
        Optional<DailyChallenge> result = dailyChallengeService.getChallengeById(challengeId);
        assertTrue(result.isPresent());
    }
}
