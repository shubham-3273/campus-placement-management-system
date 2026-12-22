package com.placement.campus_placement_system.notification.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnnouncementResponse {

    private Long announcementId;
    private String title;
    private String message;
    private String targetRole;
    private String createdByName;
    private LocalDateTime createdAt;
}
