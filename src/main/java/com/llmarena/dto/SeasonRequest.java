package com.llmarena.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SeasonRequest {
    private String name;
    private String description;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Double pointMultiplier;
}
