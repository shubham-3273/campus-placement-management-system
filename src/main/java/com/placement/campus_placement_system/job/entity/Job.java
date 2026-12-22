package com.placement.campus_placement_system.job.entity;

import com.placement.campus_placement_system.company.entity.Company;
import com.placement.campus_placement_system.job.enums.JobStatus;
import com.placement.campus_placement_system.job.enums.JobType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * JPA entity representing a job posting created by a company recruiter and approved by the TPO.
 */
@Entity
@Table(name = "jobs")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "job_id")
    private Long jobId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false, foreignKey = @ForeignKey(name = "fk_jobs_company"))
    private Company company;

    @Column(name = "job_title", nullable = false, length = 150)
    private String jobTitle;

    @Column(name = "job_description", nullable = false, columnDefinition = "TEXT")
    private String jobDescription;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "job_type", nullable = false, length = 30)
    private JobType jobType = JobType.FULL_TIME;

    @Column(name = "job_location", nullable = false, length = 150)
    private String jobLocation;

    @Column(name = "salary_package", nullable = false, precision = 12, scale = 2)
    private BigDecimal salaryPackage;

    @Builder.Default
    @Column(name = "minimum_cgpa", nullable = false, precision = 4, scale = 2)
    private BigDecimal minimumCgpa = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "maximum_backlogs", nullable = false)
    private Integer maximumBacklogs = 0;

    /**
     * Comma-separated list of eligible academic branches, e.g. "Computer Science,Information Technology".
     * Use "ALL" to permit every branch.
     */
    @Column(name = "eligible_branches", nullable = false, length = 500)
    private String eligibleBranches;

    @Column(name = "graduation_year", nullable = false)
    private Integer graduationYear;

    @Column(name = "application_deadline", nullable = false)
    private LocalDateTime applicationDeadline;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "job_status", nullable = false, length = 30)
    private JobStatus jobStatus = JobStatus.DRAFT;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Job other)) {
            return false;
        }
        return jobId != null && Objects.equals(jobId, other.jobId);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
