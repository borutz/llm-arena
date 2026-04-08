package com.llmarena.entity;

import javax.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "achievements")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Achievement {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(nullable = false)
    private String name;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AchievementType type;

    private String icon;

    @Column(name = "point_value")
    private Integer pointValue = 0;

    @Column(name = "criteria_type")
    private String criteriaType;

    @Column(name = "criteria_value")
    private Integer criteriaValue;

    @ElementCollection
    @CollectionTable(name = "achievement_tags", joinColumns = @JoinColumn(name = "achievement_id"))
    @Column(name = "tag")
    private List<String> tags = new ArrayList<>();

    @Column(name = "is_secret")
    private Boolean isSecret = false;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum AchievementType {
        BADGE, TITLE, MILESTONE, SPECIAL, SEASONAL
    }
}
