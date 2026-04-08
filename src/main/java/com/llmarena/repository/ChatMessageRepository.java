package com.llmarena.repository;

import com.llmarena.entity.ChatMessage;
import com.llmarena.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, UUID> {
    List<ChatMessage> findByTeamOrderByCreatedAtDesc(Team team);
    
    @Query("SELECT cm FROM ChatMessage cm WHERE cm.team.id = :teamId ORDER BY cm.createdAt DESC")
    List<ChatMessage> findByTeamIdOrderByCreatedAtDesc(@Param("teamId") UUID teamId);
    
    @Query("SELECT cm FROM ChatMessage cm WHERE cm.team.id = :teamId AND cm.sessionId = :sessionId ORDER BY cm.createdAt ASC")
    List<ChatMessage> findByTeamIdAndSessionId(@Param("teamId") UUID teamId, @Param("sessionId") UUID sessionId);
}
