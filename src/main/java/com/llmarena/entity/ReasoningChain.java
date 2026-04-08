package com.llmarena.entity;

import javax.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "reasoning_chains")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReasoningChain {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attempt_id", nullable = false)
    private ChallengeAttempt attempt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String thought;

    @Column(name = "step_number", nullable = false)
    private Integer stepNumber;

    @Column(name = "parent_step_id")
    private UUID parentStepId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StepType stepType;

    @Column(name = "confidence_score")
    private Double confidenceScore = 0.0;

    @Column(name = "is_validated")
    private Boolean isValidated = false;

    @Column(columnDefinition = "TEXT")
    private String validationNotes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum StepType {
        OBSERVATION, HYPOTHESIS, REASONING, CALCULATION, VERIFICATION, CONCLUSION, REVISION
    }
}
