package com.placement.campus_placement_system.notification.controller;

import com.placement.campus_placement_system.config.SecurityUtils;
import com.placement.campus_placement_system.notification.dto.request.AnnouncementRequest;
import com.placement.campus_placement_system.notification.dto.response.AnnouncementResponse;
import com.placement.campus_placement_system.notification.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tpo/announcements")
@RequiredArgsConstructor
public class TpoAnnouncementController {

    private final NotificationService notificationService;

    @PostMapping
    public ResponseEntity<AnnouncementResponse> create(
            @Valid @RequestBody AnnouncementRequest request,
            Authentication auth
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(notificationService.createAnnouncement(SecurityUtils.getCurrentUserId(auth), request));
    }

    @GetMapping
    public ResponseEntity<List<AnnouncementResponse>> listAll() {
        return ResponseEntity.ok(notificationService.getAllAnnouncements());
    }
}
