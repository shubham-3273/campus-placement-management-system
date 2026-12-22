package com.placement.campus_placement_system.job.repository;

import com.placement.campus_placement_system.job.entity.Job;
import com.placement.campus_placement_system.job.enums.JobStatus;
import com.placement.campus_placement_system.job.enums.JobType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface JobRepository extends JpaRepository<Job, Long> {

    @Query("SELECT j FROM Job j JOIN FETCH j.company WHERE j.jobId = :jobId")
    Optional<Job> findWithCompanyById(@Param("jobId") Long jobId);

    @Query(value = """
            SELECT j FROM Job j JOIN FETCH j.company c
            WHERE c.companyId = :companyId
              AND (:status IS NULL OR j.jobStatus = :status)
            """,
            countQuery = """
            SELECT COUNT(j) FROM Job j
            WHERE j.company.companyId = :companyId
              AND (:status IS NULL OR j.jobStatus = :status)
            """)
    Page<Job> findByCompanyIdAndStatus(
            @Param("companyId") Long companyId,
            @Param("status") JobStatus status,
            Pageable pageable
    );

    @Query(value = """
            SELECT j FROM Job j JOIN FETCH j.company c
            WHERE (:status IS NULL OR j.jobStatus = :status)
              AND (:search IS NULL OR LOWER(j.jobTitle) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))
                   OR LOWER(c.companyName) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))
                   OR LOWER(j.jobLocation) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
            """,
            countQuery = """
            SELECT COUNT(j) FROM Job j JOIN j.company c
            WHERE (:status IS NULL OR j.jobStatus = :status)
              AND (:search IS NULL OR LOWER(j.jobTitle) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))
                   OR LOWER(c.companyName) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))
                   OR LOWER(j.jobLocation) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
            """)
    Page<Job> searchAllJobs(
            @Param("status") JobStatus status,
            @Param("search") String search,
            Pageable pageable
    );

    @Query(value = """
            SELECT j FROM Job j JOIN FETCH j.company c
            WHERE j.jobStatus = com.placement.campus_placement_system.job.enums.JobStatus.APPROVED
              AND (:jobType IS NULL OR j.jobType = :jobType)
              AND (:search IS NULL OR LOWER(j.jobTitle) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))
                   OR LOWER(c.companyName) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))
                   OR LOWER(j.jobLocation) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
              AND (:branch IS NULL OR LOWER(j.eligibleBranches) = 'all'
                   OR LOWER(j.eligibleBranches) LIKE LOWER(CONCAT('%', CAST(:branch AS string), '%')))
            """,
            countQuery = """
            SELECT COUNT(j) FROM Job j JOIN j.company c
            WHERE j.jobStatus = com.placement.campus_placement_system.job.enums.JobStatus.APPROVED
              AND (:jobType IS NULL OR j.jobType = :jobType)
              AND (:search IS NULL OR LOWER(j.jobTitle) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))
                   OR LOWER(c.companyName) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))
                   OR LOWER(j.jobLocation) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
              AND (:branch IS NULL OR LOWER(j.eligibleBranches) = 'all'
                   OR LOWER(j.eligibleBranches) LIKE LOWER(CONCAT('%', CAST(:branch AS string), '%')))
            """)
    Page<Job> searchApprovedJobs(
            @Param("search") String search,
            @Param("jobType") JobType jobType,
            @Param("branch") String branch,
            Pageable pageable
    );

    @Query("SELECT j FROM Job j JOIN FETCH j.company WHERE j.jobStatus = :status ORDER BY j.applicationDeadline ASC")
    List<Job> findAllWithCompanyByStatus(@Param("status") JobStatus status);

    long countByJobStatus(JobStatus status);

    long countByCompany_CompanyId(Long companyId);
}
