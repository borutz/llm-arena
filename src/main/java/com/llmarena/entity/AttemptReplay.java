package com.llmarena.entity;

import javax.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "attempt_replays")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttemptReplay {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attempt_id", nullable = false)
    private ChallengeAttempt attempt;

    @ElementCollection
    @CollectionTable(name = "replay_events", joinColumns = @JoinColumn(name = "replay_id"))
    @OrderColumn(name = "event_order")
    @Column(name = "event_data", columnDefinition = "TEXT")
    private List<String> events;

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    @Column(name = "final_score")
    private Integer finalScore;

    @Column(name = "is_compressed")
    private Boolean isCompressed = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
