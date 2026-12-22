package com.placement.campus_placement_system.notification.event;

import com.placement.campus_placement_system.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Listens for internal {@link NotificationEvent} publications and persists deduplicated notifications.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationEventListener {

    private final NotificationService notificationService;

    @EventListener
    public void handleNotificationEvent(NotificationEvent event) {
        log.debug("Handling notification event type={} for userId={}", event.type(), event.recipientUserId());
        notificationService.createNotificationIfNotExists(
                event.recipientUserId(),
                event.title(),
                event.message(),
                event.type(),
                event.dedupKey()
        );
    }
}
