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
class GameServiceTest {

    @Mock
    private ChallengeAttemptRepository attemptRepository;

    @Mock
    private TeamRepository teamRepository;

    @Mock
    private ChallengeRepository challengeRepository;

    @Mock
    private AgentRepository agentRepository;

    @Mock
    private AgentContributionRepository contributionRepository;

    @Mock
    private AgentService agentService;

    @Mock
    private ChallengeValidator validator;

    @InjectMocks
    private GameService gameService;

    private Team testTeam;
    private Challenge testChallenge;
    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(UUID.randomUUID())
                .username("testuser")
                .email("test@test.com")
                .role(User.Role.PLAYER)
                .build();

        testTeam = Team.builder()
                .id(UUID.randomUUID())
                .name("Test Team")
                .status(Team.TeamStatus.ACTIVE)
                .createdBy(testUser)
                .members(new ArrayList<>())
                .build();

        testChallenge = Challenge.builder()
                .id(UUID.randomUUID())
                .title("Test Challenge")
                .difficulty(Challenge.Difficulty.MEDIUM)
                .category(Challenge.Category.CODING)
                .pointValue(100)
                .timeLimit(30)
                .status(Challenge.ChallengeStatus.ACTIVE)
                .build();
    }

    @Test
    void testStartAttempt_Success() {
        when(teamRepository.findById(any())).thenReturn(Optional.of(testTeam));
        when(challengeRepository.findById(any())).thenReturn(Optional.of(testChallenge));
        when(attemptRepository.findActiveAttempt(any(), any())).thenReturn(Optional.empty());
        when(attemptRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var request = new com.llmarena.dto.StartAttemptRequest();
        request.setTeamId(testTeam.getId());
        request.setChallengeId(testChallenge.getId());

        var result = gameService.startAttempt(request, testUser);

        assertNotNull(result);
        assertEquals(testTeam.getId(), result.getTeamId());
        assertEquals(testChallenge.getId(), result.getChallengeId());
        verify(attemptRepository).save(any(ChallengeAttempt.class));
    }

    @Test
    void testStartAttempt_ChallengeNotActive() {
        testChallenge.setStatus(Challenge.ChallengeStatus.ARCHIVED);
        when(teamRepository.findById(any())).thenReturn(Optional.of(testTeam));
        when(challengeRepository.findById(any())).thenReturn(Optional.of(testChallenge));

        var request = new com.llmarena.dto.StartAttemptRequest();
        request.setTeamId(testTeam.getId());
        request.setChallengeId(testChallenge.getId());

        assertThrows(com.llmarena.exception.BadRequestException.class,
                () -> gameService.startAttempt(request, testUser));
    }

    @Test
    void testStartAttempt_ExistingActiveAttempt() {
        ChallengeAttempt existing = ChallengeAttempt.builder()
                .team(testTeam)
                .challenge(testChallenge)
                .status(ChallengeAttempt.AttemptStatus.IN_PROGRESS)
                .build();

        when(teamRepository.findById(any())).thenReturn(Optional.of(testTeam));
        when(challengeRepository.findById(any())).thenReturn(Optional.of(testChallenge));
        when(attemptRepository.findActiveAttempt(any(), any())).thenReturn(Optional.of(existing));

        var request = new com.llmarena.dto.StartAttemptRequest();
        request.setTeamId(testTeam.getId());
        request.setChallengeId(testChallenge.getId());

        assertThrows(com.llmarena.exception.BadRequestException.class,
                () -> gameService.startAttempt(request, testUser));
    }
}
