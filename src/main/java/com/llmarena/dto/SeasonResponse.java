package com.llmarena.dto;

import com.llmarena.entity.Season;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeasonResponse {
    private UUID id;
    private String name;
    private String description;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Season.SeasonStatus status;
    private Integer totalParticipants;
    private Double pointMultiplier;
}
