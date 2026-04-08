package com.llmarena.dto;

import com.llmarena.entity.ChallengeAttempt;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttemptResponse {
    private UUID id;
    private UUID teamId;
    private String teamName;
    private UUID challengeId;
    private String challengeTitle;
    private ChallengeAttempt.AttemptStatus status;
    private String submission;
    private String validationResult;
    private Integer scoreAwarded;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
}
