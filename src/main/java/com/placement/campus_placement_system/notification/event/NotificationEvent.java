package com.placement.campus_placement_system.notification.event;

import com.placement.campus_placement_system.notification.enums.NotificationType;

/**
 * Internal Spring application event published by domain modules to generate
 * deduplicated user notifications cleanly without tight coupling.
 */
public record NotificationEvent(
        Long recipientUserId,
        String title,
        String message,
        NotificationType type,
        String dedupKey
) {
}
