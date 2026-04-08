package com.llmarena.entity;

import javax.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "moderation_queue")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ModerationItem {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "item_type", nullable = false)
    private ItemType itemType;

    @Column(name = "item_id", nullable = false)
    private UUID itemId;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReportReason reason;

    @Column(name = "reported_by")
    private UUID reportedBy;

    @Column(name = "reported_at", nullable = false, updatable = false)
    private LocalDateTime reportedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ModerationStatus status;

    @Column(name = "reviewed_by")
    private UUID reviewedBy;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(columnDefinition = "TEXT")
    private String reviewNotes;

    @Column(columnDefinition = "TEXT")
    private String actionTaken;

    @PrePersist
    protected void onCreate() {
        reportedAt = LocalDateTime.now();
        if (status == null) {
            status = ModerationStatus.PENDING;
        }
    }

    public enum ItemType {
        AGENT, TEAM, CHALLENGE, SUBMISSION, AGENT_MESSAGE
    }

    public enum ReportReason {
        SPAM, INAPPROPRIATE_CONTENT, CHEATING, HARASSMENT, OTHER
    }

    public enum ModerationStatus {
        PENDING, APPROVED, REJECTED, ESCALATED
    }
}
