package com.llmarena.entity;

import javax.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "llm_votes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LlmVote {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "challenge_id", nullable = false)
    private Challenge challenge;

    @Column(name = "voting_session_id", nullable = false)
    private UUID votingSessionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "voter_agent_id", nullable = false)
    private Agent voterAgent;

    @Column(name = "voted_agent_id", nullable = false)
    private UUID votedAgentId;

    @Column(name = "voted_team_id")
    private UUID votedTeamId;

    @Column(name = "vote_score")
    private Integer voteScore = 0;

    @Column(columnDefinition = "TEXT")
    private String reasoning;

    @Column(name = "is_final")
    private Boolean isFinal = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
