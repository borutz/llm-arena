package com.llmarena.entity;

import javax.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "debates")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Debate {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(nullable = false)
    private String topic;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "challenge_id")
    private Challenge challenge;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_pro_id")
    private Team teamPro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_con_id")
    private Team teamCon;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DebateStatus status;

    @Column(name = "pro_score")
    private Integer proScore = 0;

    @Column(name = "con_score")
    private Integer conScore = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "winner_id")
    private Team winner;

    @Column(name = "round_limit")
    private Integer roundLimit = 5;

    @Column(name = "current_round")
    private Integer currentRound = 0;

    @Column(name = "starts_at")
    private LocalDateTime startsAt;

    @Column(name = "ends_at")
    private LocalDateTime endsAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) {
            status = DebateStatus.SCHEDULED;
        }
    }

    public enum DebateStatus {
        SCHEDULED, IN_PROGRESS, VOTING, COMPLETED, CANCELLED
    }
}
