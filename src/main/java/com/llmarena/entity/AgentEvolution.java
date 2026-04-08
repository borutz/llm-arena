package com.llmarena.entity;

import javax.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "agent_evolutions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgentEvolution {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ElementCollection
    @CollectionTable(name = "evolution_ingredients", joinColumns = @JoinColumn(name = "evolution_id"))
    @Column(name = "agent_id")
    private List<UUID> ingredientAgentIds;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "result_agent_id")
    private Agent resultAgent;

    @Column(name = "success_rate")
    private Double successRate = 0.5;

    @Column(name = "required_xp")
    private Integer requiredXp = 1000;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EvolutionStatus status;

    @Column(name = "evolution_stats", columnDefinition = "TEXT")
    private String evolutionStats;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) {
            status = EvolutionStatus.AVAILABLE;
        }
    }

    public enum EvolutionStatus {
        AVAILABLE, IN_PROGRESS, COMPLETED, FAILED
    }
}
