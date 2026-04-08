package com.llmarena.service;

import com.llmarena.entity.*;
import com.llmarena.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class SpectatorService {

    @Autowired
    private SpectatorSessionRepository sessionRepository;

    @Autowired
    private AttemptReplayRepository replayRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Transactional
    public SpectatorSession createSession(UUID attemptId) {
        SpectatorSession session = SpectatorSession.builder()
                .attemptId(attemptId)
                .isActive(true)
                .viewerCount(0)
                .expiresAt(LocalDateTime.now().plusHours(24))
                .build();
        return sessionRepository.save(session);
    }

    public String getSpectatorToken(UUID attemptId) {
        SpectatorSession session = sessionRepository.findByAttemptId(attemptId)
                .orElseGet(() -> createSession(attemptId));
        return session.getSpectatorToken();
    }

    @Transactional
    public void incrementViewers(UUID attemptId) {
        SpectatorSession session = sessionRepository.findByAttemptId(attemptId)
                .orElseThrow(() -> new RuntimeException("Session not found"));
        session.setViewerCount(session.getViewerCount() + 1);
        sessionRepository.save(session);
    }

    @Transactional
    public void broadcastUpdate(UUID attemptId, Object update) {
        SpectatorSession session = sessionRepository.findByAttemptId(attemptId)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        if (!Boolean.TRUE.equals(session.getIsActive())) return;
        if (session.getExpiresAt().isBefore(LocalDateTime.now())) return;

        messagingTemplate.convertAndSend("/topic/spectate/" + attemptId, update);
    }

    public int getViewerCount(UUID attemptId) {
        return sessionRepository.findByAttemptId(attemptId)
                .map(SpectatorSession::getViewerCount)
                .orElse(0);
    }
}
