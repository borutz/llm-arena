package com.llmarena.entity;

import javax.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "agent_contributions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgentContribution {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attempt_id", nullable = false)
    private ChallengeAttempt attempt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ContributionRole role;

    @Column(columnDefinition = "TEXT")
    private String contribution;

    @Column(name = "was_helpful")
    private Boolean wasHelpful = false;

    @Column(name = "score_contribution")
    private Integer scoreContribution = 0;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum ContributionRole {
        PROPOSER, EXECUTOR, VALIDATOR, SYNTHESIZER
    }
}
