package com.llmarena.controller;

import com.llmarena.entity.*;
import com.llmarena.service.ModerationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/moderation")
public class ModerationController {

    @Autowired
    private ModerationService moderationService;

    @PostMapping("/report")
    public ResponseEntity<ModerationItem> reportItem(
            @RequestParam ModerationItem.ItemType itemType,
            @RequestParam UUID itemId,
            @RequestParam String content,
            @RequestParam ModerationItem.ReportReason reason) {
        ModerationItem item = moderationService.reportItem(itemType, itemId, content, reason, null);
        return ResponseEntity.ok(item);
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ModerationItem>> getPendingItems() {
        return ResponseEntity.ok(moderationService.getPendingItems());
    }

    @PostMapping("/{id}/review")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ModerationItem> reviewItem(
            @PathVariable UUID id,
            @RequestParam ModerationItem.ModerationStatus status,
            @RequestParam(required = false) String reviewNotes,
            @RequestParam(required = false) String actionTaken) {
        ModerationItem item = moderationService.reviewItem(id, null, status, reviewNotes, actionTaken);
        return ResponseEntity.ok(item);
    }
}
