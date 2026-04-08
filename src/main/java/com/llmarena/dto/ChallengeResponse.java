package com.llmarena.dto;

import com.llmarena.entity.Challenge;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChallengeResponse {
    private UUID id;
    private String title;
    private String description;
    private Challenge.Difficulty difficulty;
    private Challenge.Category category;
    private String problemStatement;
    private List<String> requiredCapabilities;
    private Integer pointValue;
    private Integer timeLimit;
    private Challenge.ChallengeStatus status;
    private LocalDateTime createdAt;
}
