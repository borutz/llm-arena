package com.llmarena.entity;

import javax.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "agent_self_assessments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgentSelfAssessment {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attempt_id", nullable = false)
    private ChallengeAttempt attempt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @Column(columnDefinition = "TEXT")
    private String selfEvaluation;

    @Column(name = "confidence_level")
    private Double confidenceLevel = 0.0;

    @Column(name = "estimated_correctness")
    private Double estimatedCorrectness = 0.0;

    @Column(name = "difficulty_rating")
    private Integer difficultyRating = 0;

    @Column(name = "time_estimate_seconds")
    private Integer timeEstimateSeconds = 0;

    @Column(name = "actual_time_seconds")
    private Integer actualTimeSeconds = 0;

    @Column(name = "accuracy_delta")
    private Double accuracyDelta = 0.0;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
