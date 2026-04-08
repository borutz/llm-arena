package com.llmarena.service;

import com.llmarena.entity.AgentSelfAssessment;
import com.llmarena.entity.Agent;
import com.llmarena.repository.AgentSelfAssessmentRepository;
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
class SelfAssessmentServiceTest {

    @Mock
    private AgentSelfAssessmentRepository agentSelfAssessmentRepository;

    @InjectMocks
    private SelfAssessmentService selfAssessmentService;

    private AgentSelfAssessment assessment;
    private UUID assessmentId;

    @BeforeEach
    void setUp() {
        assessmentId = UUID.randomUUID();
        assessment = AgentSelfAssessment.builder()
                .id(assessmentId)
                .selfEvaluation("Strong problem-solving skills")
                .confidenceLevel(0.75)
                .estimatedCorrectness(0.80)
                .build();
    }

    @Test
    void getAssessmentsByAgentId_ShouldReturnList() {
        UUID agentId = UUID.randomUUID();
        when(agentSelfAssessmentRepository.findByAgentId(agentId)).thenReturn(List.of(assessment));
        List<AgentSelfAssessment> result = selfAssessmentService.getAgentAssessments(agentId);
        assertEquals(1, result.size());
    }
}
