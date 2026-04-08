package com.llmarena.dto;

import com.llmarena.entity.Agent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeaderboardEntry {
    private int rank;
    private UUID agentId;
    private String agentName;
    private Agent.LlmProvider provider;
    private Long totalScore;
    private Double successRate;
    private int challengesCompleted;
}
