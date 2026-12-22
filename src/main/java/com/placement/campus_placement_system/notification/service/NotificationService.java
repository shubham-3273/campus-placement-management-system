package com.placement.campus_placement_system.notification.service;

import com.placement.campus_placement_system.auth.entity.User;
import com.placement.campus_placement_system.auth.enums.Role;
import com.placement.campus_placement_system.auth.repository.UserRepository;
import com.placement.campus_placement_system.exception.ResourceNotFoundException;
import com.placement.campus_placement_system.notification.dto.request.AnnouncementRequest;
import com.placement.campus_placement_system.notification.dto.response.AnnouncementResponse;
import com.placement.campus_placement_system.notification.dto.response.NotificationResponse;
import com.placement.campus_placement_system.notification.entity.Announcement;
import com.placement.campus_placement_system.notification.entity.Notification;
import com.placement.campus_placement_system.notification.enums.NotificationType;
import com.placement.campus_placement_system.notification.repository.AnnouncementRepository;
import com.placement.campus_placement_system.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final AnnouncementRepository announcementRepository;
    private final UserRepository userRepository;

    @Transactional
    public void createNotificationIfNotExists(
            Long recipientUserId,
            String title,
            String message,
            NotificationType type,
            String dedupKey
    ) {
        if (dedupKey != null && notificationRepository.existsByDedupKey(dedupKey)) {
            return;
        }
        userRepository.findById(recipientUserId).ifPresent(recipient -> {
            Notification n = Notification.builder()
                    .recipient(recipient)
                    .title(title)
                    .message(message)
                    .notificationType(type)
                    .dedupKey(dedupKey)
                    .isRead(Boolean.FALSE)
                    .build();
            notificationRepository.save(n);
        });
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getUserNotifications(Long userId, Pageable pageable) {
        return notificationRepository.findByRecipient_UserIdOrderByCreatedAtDesc(userId, pageable)
                .map(this::toNotificationResponse);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByRecipient_UserIdAndIsReadFalse(userId);
    }

    @Transactional
    public NotificationResponse markAsRead(Long userId, Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + notificationId));
        if (!notification.getRecipient().getUserId().equals(userId)) {
            throw new AccessDeniedException("You can only mark your own notifications as read");
        }
        notification.setIsRead(Boolean.TRUE);
        return toNotificationResponse(notificationRepository.save(notification));
    }

    @Transactional
    public int markAllAsRead(Long userId) {
        return notificationRepository.markAllReadByRecipient(userId);
    }

    @Transactional
    public AnnouncementResponse createAnnouncement(Long tpoUserId, AnnouncementRequest request) {
        User creator = userRepository.findById(tpoUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Announcement announcement = Announcement.builder()
                .createdBy(creator)
                .title(request.getTitle().trim())
                .message(request.getMessage().trim())
                .targetRole(request.getTargetRole())
                .build();
        Announcement saved = announcementRepository.save(announcement);

        // Fan out notifications to matching active users
        List<User> recipients = userRepository.findAll().stream()
                .filter(u -> Boolean.TRUE.equals(u.getActive()))
                .filter(u -> "ALL".equals(saved.getTargetRole()) || u.getRole().name().equals(saved.getTargetRole()))
                .toList();

        for (User recipient : recipients) {
            createNotificationIfNotExists(
                    recipient.getUserId(),
                    saved.getTitle(),
                    saved.getMessage(),
                    NotificationType.ANNOUNCEMENT,
                    "ANN_" + saved.getAnnouncementId() + "_U_" + recipient.getUserId()
            );
        }

        log.info("TPO userId={} published announcement id={} to {} recipients",
                tpoUserId, saved.getAnnouncementId(), recipients.size());
        return toAnnouncementResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<AnnouncementResponse> getAllAnnouncements() {
        return announcementRepository.findAllOrdered().stream().map(this::toAnnouncementResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<AnnouncementResponse> getAnnouncementsForRole(Role role) {
        return announcementRepository.findVisibleForRole(role.name()).stream().map(this::toAnnouncementResponse).toList();
    }

    private NotificationResponse toNotificationResponse(Notification n) {
        return NotificationResponse.builder()
                .notificationId(n.getNotificationId())
                .title(n.getTitle())
                .message(n.getMessage())
                .notificationType(n.getNotificationType())
                .isRead(n.getIsRead())
                .createdAt(n.getCreatedAt())
                .build();
    }

    private AnnouncementResponse toAnnouncementResponse(Announcement a) {
        return AnnouncementResponse.builder()
                .announcementId(a.getAnnouncementId())
                .title(a.getTitle())
                .message(a.getMessage())
                .targetRole(a.getTargetRole())
                .createdByName(a.getCreatedBy().getName())
                .createdAt(a.getCreatedAt())
                .build();
    }
}
