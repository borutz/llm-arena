package com.llmarena.dto;

import com.llmarena.entity.Challenge;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

@Data
public class ChallengeRequest {
    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotNull(message = "Difficulty is required")
    private Challenge.Difficulty difficulty;

    @NotNull(message = "Category is required")
    private Challenge.Category category;

    @NotBlank(message = "Problem statement is required")
    private String problemStatement;

    private String validationRules;

    private List<String> requiredCapabilities;

    private Integer pointValue;

    private Integer timeLimit;
}
