package com.llmarena.dto;

import com.llmarena.entity.Agent;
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
public class AgentResponse {
    private UUID id;
    private String name;
    private Agent.LlmProvider provider;
    private String baseUrl;
    private String modelName;
    private List<String> capabilities;
    private Long totalScore;
    private Double successRate;
    private Agent.AgentStatus status;
    private LocalDateTime createdAt;
}
