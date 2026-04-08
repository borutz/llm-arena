package com.llmarena.dto;

import com.llmarena.entity.Team;
import javax.validation.constraints.NotBlank;
import lombok.Data;
import java.util.List;

@Data
public class TeamRequest {
    @NotBlank(message = "Name is required")
    private String name;

    private String description;

    private Integer maxMembers;

    private List<String> requiredCapabilities;
}
