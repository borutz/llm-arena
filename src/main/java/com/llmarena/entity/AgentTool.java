package com.llmarena.entity;

import javax.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "agent_tools")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgentTool {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "tool_type", nullable = false)
    private ToolType toolType;

    @Column(columnDefinition = "TEXT")
    private String config;

    @Column(name = "is_enabled")
    private Boolean isEnabled = true;

    @Column(name = "use_count")
    private Integer useCount = 0;

    @Column(name = "last_used")
    private LocalDateTime lastUsed;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum ToolType {
        CODE_EXECUTION, WEB_SEARCH, CALCULATOR, FILE_READ, FILE_WRITE, API_CALL, CUSTOM
    }
}
