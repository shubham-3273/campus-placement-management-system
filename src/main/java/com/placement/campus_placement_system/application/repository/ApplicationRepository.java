package com.placement.campus_placement_system.application.repository;

import com.placement.campus_placement_system.application.entity.Application;
import com.placement.campus_placement_system.application.enums.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    boolean existsByStudent_StudentIdAndJob_JobId(Long studentId, Long jobId);

    @Query("""
            SELECT a FROM Application a
            JOIN FETCH a.student s JOIN FETCH s.user
            JOIN FETCH a.job j JOIN FETCH j.company
            WHERE a.applicationId = :applicationId
            """)
    Optional<Application> findWithFullDetailsById(@Param("applicationId") Long applicationId);

    @Query(value = """
            SELECT a FROM Application a
            JOIN FETCH a.student s JOIN FETCH s.user
            JOIN FETCH a.job j JOIN FETCH j.company
            WHERE s.user.userId = :userId
            """,
            countQuery = """
            SELECT COUNT(a) FROM Application a WHERE a.student.user.userId = :userId
            """)
    Page<Application> findByStudentUserId(@Param("userId") Long userId, Pageable pageable);

    @Query(value = """
            SELECT a FROM Application a
            JOIN FETCH a.student s JOIN FETCH s.user
            JOIN FETCH a.job j JOIN FETCH j.company
            WHERE j.jobId = :jobId
              AND (:status IS NULL OR a.applicationStatus = :status)
            """,
            countQuery = """
            SELECT COUNT(a) FROM Application a
            WHERE a.job.jobId = :jobId
              AND (:status IS NULL OR a.applicationStatus = :status)
            """)
    Page<Application> findByJobIdAndStatus(
            @Param("jobId") Long jobId,
            @Param("status") ApplicationStatus status,
            Pageable pageable
    );

    @Query(value = """
            SELECT a FROM Application a
            JOIN FETCH a.student s JOIN FETCH s.user
            JOIN FETCH a.job j JOIN FETCH j.company
            WHERE (:status IS NULL OR a.applicationStatus = :status)
              AND (:branch IS NULL OR LOWER(s.branch) = LOWER(CAST(:branch AS string)))
              AND (:jobId IS NULL OR j.jobId = :jobId)
            """,
            countQuery = """
            SELECT COUNT(a) FROM Application a
            JOIN a.student s
            WHERE (:status IS NULL OR a.applicationStatus = :status)
              AND (:branch IS NULL OR LOWER(s.branch) = LOWER(CAST(:branch AS string)))
              AND (:jobId IS NULL OR a.job.jobId = :jobId)
            """)
    Page<Application> findAllFiltered(
            @Param("status") ApplicationStatus status,
            @Param("branch") String branch,
            @Param("jobId") Long jobId,
            Pageable pageable
    );

    @Query("SELECT a FROM Application a JOIN FETCH a.job j JOIN FETCH j.company WHERE a.student.user.userId = :userId")
    List<Application> findAllByStudentUserId(@Param("userId") Long userId);

    long countByApplicationStatus(ApplicationStatus status);

    long countByJob_Company_CompanyId(Long companyId);

    long countByJob_Company_CompanyIdAndApplicationStatus(Long companyId, ApplicationStatus status);
}
