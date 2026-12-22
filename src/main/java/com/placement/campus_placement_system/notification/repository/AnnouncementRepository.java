package com.placement.campus_placement_system.notification.repository;

import com.placement.campus_placement_system.notification.entity.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    @Query("SELECT a FROM Announcement a JOIN FETCH a.createdBy ORDER BY a.createdAt DESC")
    List<Announcement> findAllOrdered();

    @Query("SELECT a FROM Announcement a JOIN FETCH a.createdBy WHERE a.targetRole = 'ALL' OR a.targetRole = :role ORDER BY a.createdAt DESC")
    List<Announcement> findVisibleForRole(@Param("role") String role);
}
