package com.placement.campus_placement_system.notification.repository;

import com.placement.campus_placement_system.notification.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Page<Notification> findByRecipient_UserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    long countByRecipient_UserIdAndIsReadFalse(Long userId);

    boolean existsByDedupKey(String dedupKey);

    @Modifying
    @Query("UPDATE Notification n SET n.isRead = TRUE WHERE n.recipient.userId = :userId AND n.isRead = FALSE")
    int markAllReadByRecipient(@Param("userId") Long userId);
}
