package com.placement.campus_placement_system.notification.controller;

import com.placement.campus_placement_system.config.SecurityUtils;
import com.placement.campus_placement_system.notification.dto.response.AnnouncementResponse;
import com.placement.campus_placement_system.notification.dto.response.NotificationResponse;
import com.placement.campus_placement_system.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/notifications")
    public ResponseEntity<Page<NotificationResponse>> list(
            @PageableDefault(size = 20) Pageable pageable,
            Authentication auth
    ) {
        return ResponseEntity.ok(
                notificationService.getUserNotifications(SecurityUtils.getCurrentUserId(auth), pageable)
        );
    }

    @GetMapping("/notifications/unread-count")
    public ResponseEntity<Map<String, Long>> unreadCount(Authentication auth) {
        long count = notificationService.getUnreadCount(SecurityUtils.getCurrentUserId(auth));
        return ResponseEntity.ok(Map.of("unreadCount", count));
    }

    @PatchMapping("/notifications/{notificationId}/read")
    public ResponseEntity<NotificationResponse> markRead(@PathVariable Long notificationId, Authentication auth) {
        return ResponseEntity.ok(
                notificationService.markAsRead(SecurityUtils.getCurrentUserId(auth), notificationId)
        );
    }

    @PatchMapping("/notifications/read-all")
    public ResponseEntity<Map<String, Integer>> markAllRead(Authentication auth) {
        int updated = notificationService.markAllAsRead(SecurityUtils.getCurrentUserId(auth));
        return ResponseEntity.ok(Map.of("markedRead", updated));
    }

    @GetMapping("/announcements")
    public ResponseEntity<List<AnnouncementResponse>> visibleAnnouncements(Authentication auth) {
        return ResponseEntity.ok(
                notificationService.getAnnouncementsForRole(SecurityUtils.getCurrentUser(auth).getRole())
        );
    }
}
