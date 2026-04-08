package com.llmarena.service;

import com.llmarena.entity.*;
import com.llmarena.exception.*;
import com.llmarena.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ModerationService {

    @Autowired
    private ModerationRepository moderationRepository;

    @Transactional
    public ModerationItem reportItem(ModerationItem.ItemType itemType, UUID itemId, 
            String content, ModerationItem.ReportReason reason, UUID reportedBy) {
        ModerationItem item = ModerationItem.builder()
                .itemType(itemType)
                .itemId(itemId)
                .content(content)
                .reason(reason)
                .reportedBy(reportedBy)
                .status(ModerationItem.ModerationStatus.PENDING)
                .build();

        return moderationRepository.save(item);
    }

    public List<ModerationItem> getPendingItems() {
        return moderationRepository.findByStatusOrderByReportedAtDesc(ModerationItem.ModerationStatus.PENDING);
    }

    @Transactional
    public ModerationItem reviewItem(UUID itemId, UUID reviewedBy, ModerationItem.ModerationStatus status, 
            String reviewNotes, String actionTaken) {
        ModerationItem item = moderationRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Moderation item not found"));

        item.setReviewedBy(reviewedBy);
        item.setReviewedAt(LocalDateTime.now());
        item.setStatus(status);
        item.setReviewNotes(reviewNotes);
        item.setActionTaken(actionTaken);

        if (actionTaken != null) {
            executeAction(item);
        }

        return moderationRepository.save(item);
    }

    private void executeAction(ModerationItem item) {
        switch (item.getActionTaken()) {
            case "BAN_AGENT":
                banAgent(item.getItemId());
                break;
            case "REMOVE_TEAM":
                removeTeam(item.getItemId());
                break;
            case "ARCHIVE_CHALLENGE":
                archiveChallenge(item.getItemId());
                break;
        }
    }

    private void banAgent(UUID agentId) {
    }

    private void removeTeam(UUID teamId) {
    }

    private void archiveChallenge(UUID challengeId) {
    }

    @Transactional
    public void escalateItem(UUID itemId) {
        ModerationItem item = moderationRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Moderation item not found"));
        item.setStatus(ModerationItem.ModerationStatus.ESCALATED);
        moderationRepository.save(item);
    }
}
