package com.llmarena.entity;

import javax.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "challenges")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Challenge {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Difficulty difficulty;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category category;

    @Column(name = "problem_statement", columnDefinition = "TEXT")
    private String problemStatement;

    @Column(name = "validation_rules", columnDefinition = "TEXT")
    private String validationRules;

    @ElementCollection
    @CollectionTable(name = "challenge_required_capabilities", joinColumns = @JoinColumn(name = "challenge_id"))
    @Column(name = "capability")
    private List<String> requiredCapabilities = new ArrayList<>();

    @Column(name = "point_value")
    private Integer pointValue = 100;

    @Column(name = "time_limit")
    private Integer timeLimit = 30;

    @Column(name = "is_multi_turn")
    private Boolean isMultiTurn = false;

    @Column(name = "max_rounds")
    private Integer maxRounds = 5;

    @Column(name = "requires_tools")
    private Boolean requiresTools = false;

    @Column(name = "season_id")
    private UUID seasonId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ChallengeStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) {
            status = ChallengeStatus.ACTIVE;
        }
    }

    public enum Difficulty {
        EASY, MEDIUM, HARD, EXPERT
    }

    public enum Category {
        MATH, LOGIC, CODING, RESEARCH, CREATIVE,
        REASONING, ANALYSIS, CODE_REVIEW, DEBUGGING, PROMPT_ENGINEERING
    }

    public enum ChallengeStatus {
        ACTIVE, COMPLETED, ARCHIVED
    }
}
