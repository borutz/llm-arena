package com.llmarena.entity;

import javax.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "agent_skills")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgentSkill {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    @Column(name = "current_level")
    private Integer currentLevel = 0;

    @Column(name = "xp_invested")
    private Integer xpInvested = 0;

    @Column(name = "unlocked_at")
    private LocalDateTime unlockedAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        if (unlockedAt == null && currentLevel > 0) {
            unlockedAt = LocalDateTime.now();
        }
    }
}
