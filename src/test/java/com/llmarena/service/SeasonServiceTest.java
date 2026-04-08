package com.llmarena.service;

import com.llmarena.entity.*;
import com.llmarena.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SeasonServiceTest {

    @Mock
    private SeasonRepository seasonRepository;

    @Mock
    private SeasonRankingRepository rankingRepository;

    @Mock
    private AgentRepository agentRepository;

    @InjectMocks
    private SeasonService seasonService;

    private Season testSeason;
    private Agent testAgent;

    @BeforeEach
    void setUp() {
        testSeason = Season.builder()
                .id(UUID.randomUUID())
                .name("Season 1")
                .description("Test Season")
                .startDate(LocalDateTime.now())
                .endDate(LocalDateTime.now().plusDays(90))
                .status(Season.SeasonStatus.ACTIVE)
                .pointMultiplier(1.5)
                .build();

        testAgent = Agent.builder()
                .id(UUID.randomUUID())
                .name("Test Agent")
                .provider(Agent.LlmProvider.OPENAI)
                .totalScore(0L)
                .build();
    }

    @Test
    void testCreateSeason() {
        com.llmarena.dto.SeasonRequest request = new com.llmarena.dto.SeasonRequest();
        request.setName("New Season");
        request.setDescription("Description");
        request.setStartDate(LocalDateTime.now());
        request.setEndDate(LocalDateTime.now().plusDays(30));
        request.setPointMultiplier(2.0);

        when(seasonRepository.save(any())).thenAnswer(invocation -> {
            Season s = invocation.getArgument(0);
            s.setId(UUID.randomUUID());
            return s;
        });

        var result = seasonService.createSeason(request);

        assertNotNull(result);
        assertEquals("New Season", result.getName());
        assertEquals(2.0, result.getPointMultiplier());
    }

    @Test
    void testGetActiveSeason_Found() {
        when(seasonRepository.findFirstByStatusOrderByStartDateDesc(Season.SeasonStatus.ACTIVE))
                .thenReturn(testSeason);

        var result = seasonService.getActiveSeason();

        assertNotNull(result);
        assertEquals("Season 1", result.getName());
    }

    @Test
    void testGetActiveSeason_NotFound() {
        when(seasonRepository.findFirstByStatusOrderByStartDateDesc(Season.SeasonStatus.ACTIVE))
                .thenReturn(null);

        assertThrows(com.llmarena.exception.ResourceNotFoundException.class,
                () -> seasonService.getActiveSeason());
    }

    @Test
    void testUpdateScore() {
        when(seasonRepository.findById(any())).thenReturn(Optional.of(testSeason));
        when(rankingRepository.findBySeasonAndAgent(any(), any())).thenReturn(Optional.empty());
        when(agentRepository.findById(any())).thenReturn(Optional.of(testAgent));
        when(rankingRepository.findBySeasonOrderByRankPositionAsc(any())).thenReturn(new ArrayList<>());
        when(rankingRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        seasonService.updateScore(testSeason.getId(), testAgent, 100);

        verify(rankingRepository).save(any(SeasonRanking.class));
    }
}
