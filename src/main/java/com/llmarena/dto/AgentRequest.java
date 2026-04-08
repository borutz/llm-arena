package com.llmarena.dto;

import com.llmarena.entity.Agent;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

@Data
public class AgentRequest {
    @NotBlank(message = "Name is required")
    private String name;

    @NotNull(message = "Provider is required")
    private Agent.LlmProvider provider;

    @NotBlank(message = "API key is required")
    private String apiKey;

    private String baseUrl;

    private String modelName;

    private List<String> capabilities;
}
