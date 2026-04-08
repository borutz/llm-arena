package com.llmarena.entity;

import javax.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "agent_memories")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgentMemory {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @Column(columnDefinition = "TEXT")
    private String context;

    @Column(name = "memory_type")
    private String memoryType;

    @Column(name = "importance_score")
    private Integer importanceScore = 0;

    @Column(name = "used_count")
    private Integer usedCount = 0;

    @Column(name = "last_used")
    private LocalDateTime lastUsed;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        lastUsed = createdAt;
    }
}
