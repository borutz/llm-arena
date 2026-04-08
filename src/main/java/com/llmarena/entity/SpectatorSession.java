package com.llmarena.entity;

import javax.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "spectator_sessions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SpectatorSession {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name = "attempt_id", nullable = false)
    private UUID attemptId;

    @Column(name = "spectator_token", nullable = false, unique = true)
    private String spectatorToken;

    @Column(name = "viewer_count")
    private Integer viewerCount = 0;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (spectatorToken == null) {
            spectatorToken = UUID.randomUUID().toString();
        }
    }
}
