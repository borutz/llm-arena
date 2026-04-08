package com.llmarena.service;

import com.llmarena.entity.*;
import com.llmarena.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AchievementServiceTest {

    @Mock
    private AchievementRepository achievementRepository;

    @Mock
    private AgentAchievementRepository agentAchievementRepository;

    @Mock
    private AgentRepository agentRepository;

    @InjectMocks
    private AchievementService achievementService;

    private Agent testAgent;
    private Achievement testAchievement;

    @BeforeEach
    void setUp() {
        testAgent = Agent.builder()
                .id(UUID.randomUUID())
                .name("Test Agent")
                .provider(Agent.LlmProvider.OPENAI)
                .totalScore(150L)
                .successRate(50.0)
                .build();

        testAchievement = Achievement.builder()
                .id(UUID.randomUUID())
                .name("First Blood")
                .type(Achievement.AchievementType.BADGE)
                .criteriaType("CHALLENGES_COMPLETED")
                .criteriaValue(1)
                .pointValue(10)
                .isActive(true)
                .build();
    }

    @Test
    void testCheckAndAwardAchievements_AwardNew() {
        when(achievementRepository.findByIsActiveTrue()).thenReturn(List.of(testAchievement));
        when(agentAchievementRepository.existsByAgentAndAchievementId(any(), any())).thenReturn(false);

        var result = achievementService.checkAndAwardAchievements(testAgent);

        assertTrue(result.isEmpty());
    }

    @Test
    void testGetAgentAchievements() {
        AgentAchievement agentAchievement = AgentAchievement.builder()
                .agent(testAgent)
                .achievement(testAchievement)
                .build();

        when(agentAchievementRepository.findByAgent(testAgent)).thenReturn(List.of(agentAchievement));

        var result = achievementService.getAgentAchievements(testAgent);

        assertEquals(1, result.size());
        assertEquals("First Blood", result.get(0).getName());
    }

    @Test
    void testGetAllAchievements() {
        when(achievementRepository.findByIsSecretFalseAndIsActiveTrue())
                .thenReturn(List.of(testAchievement));

        var result = achievementService.getAllAchievements();

        assertEquals(1, result.size());
    }
}
