package com.llmarena.entity;

import javax.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "skills")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Skill {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(name = "skill_type")
    private String skillType;

    @Column(name = "max_level")
    private Integer maxLevel = 5;

    @Column(name = "xp_cost")
    private Integer xpCost = 100;

    @Column(name = "prerequisite_skill_id")
    private UUID prerequisiteSkillId;

    @Column(name = "ability_bonus")
    private String abilityBonus;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
