package com.placement.campus_placement_system.recruitment.repository;

import com.placement.campus_placement_system.recruitment.entity.RecruitmentRound;
import com.placement.campus_placement_system.recruitment.enums.RoundStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RecruitmentRoundRepository extends JpaRepository<RecruitmentRound, Long> {

    @Query("SELECT r FROM RecruitmentRound r JOIN FETCH r.job j JOIN FETCH j.company WHERE r.roundId = :roundId")
    Optional<RecruitmentRound> findWithJobAndCompanyById(@Param("roundId") Long roundId);

    @Query("SELECT r FROM RecruitmentRound r JOIN FETCH r.job j JOIN FETCH j.company WHERE j.jobId = :jobId ORDER BY r.roundOrder ASC, r.scheduledAt ASC")
    List<RecruitmentRound> findByJobIdOrdered(@Param("jobId") Long jobId);

    @Query("SELECT r FROM RecruitmentRound r JOIN FETCH r.job j JOIN FETCH j.company ORDER BY r.scheduledAt DESC")
    List<RecruitmentRound> findAllWithDetails();

    @Query("""
            SELECT r FROM RecruitmentRound r
            JOIN FETCH r.job j JOIN FETCH j.company
            WHERE j.jobId IN (
                SELECT a.job.jobId FROM Application a
                WHERE a.student.user.userId = :userId
                  AND a.applicationStatus NOT IN (
                      com.placement.campus_placement_system.application.enums.ApplicationStatus.REJECTED,
                      com.placement.campus_placement_system.application.enums.ApplicationStatus.DECLINED
                  )
            )
            ORDER BY r.scheduledAt ASC
            """)
    List<RecruitmentRound> findUpcomingForStudent(@Param("userId") Long userId);

    long countByStatus(RoundStatus status);
}
