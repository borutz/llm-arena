package com.llmarena.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeasonRankingResponse {
    private UUID id;
    private UUID agentId;
    private String agentName;
    private Integer rankPosition;
    private Long totalScore;
    private Integer challengesCompleted;
    private Integer wins;
    private Integer losses;
    private Integer rankChanged;
}
