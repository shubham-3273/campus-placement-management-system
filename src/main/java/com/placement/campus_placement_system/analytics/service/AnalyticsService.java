package com.placement.campus_placement_system.analytics.service;

import com.placement.campus_placement_system.analytics.dto.*;
import com.placement.campus_placement_system.application.enums.ApplicationStatus;
import com.placement.campus_placement_system.auth.enums.Role;
import com.placement.campus_placement_system.company.enums.CompanyStatus;
import com.placement.campus_placement_system.job.enums.JobStatus;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Computes campus placement analytics using database-level JPQL aggregation queries.
 *
 * Placement Percentage formula:
 *   placedStudents = DISTINCT students holding at least one application in SELECTED, OFFERED, or ACCEPTED
 *   placementPercentage = totalStudentProfiles == 0 ? 0.0 : round((placedStudents / totalStudentProfiles) * 100, 2)
 */
@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final EntityManager em;

    @Transactional(readOnly = true)
    public DashboardAnalyticsResponse getDashboardMetrics() {
        long registeredStudents = queryLong(
                "SELECT COUNT(u) FROM User u WHERE u.role = :role",
                Map.of("role", Role.STUDENT)
        );
        long totalProfiles = queryLong("SELECT COUNT(s) FROM Student s", Map.of());
        long completeProfiles = queryLong("""
                SELECT COUNT(s) FROM Student s
                WHERE s.rollNumber IS NOT NULL AND s.phoneNumber IS NOT NULL
                  AND s.branch IS NOT NULL AND s.graduationYear IS NOT NULL
                  AND s.cgpa IS NOT NULL AND s.activeBacklogs IS NOT NULL
                  AND s.dateOfBirth IS NOT NULL
                """, Map.of());

        long totalCompanies = queryLong("SELECT COUNT(c) FROM Company c", Map.of());
        long approvedCompanies = queryLong(
                "SELECT COUNT(c) FROM Company c WHERE c.status = :st",
                Map.of("st", CompanyStatus.APPROVED)
        );
        long pendingCompanies = queryLong(
                "SELECT COUNT(c) FROM Company c WHERE c.status = :st",
                Map.of("st", CompanyStatus.PENDING)
        );

        long activeJobs = queryLong(
                "SELECT COUNT(j) FROM Job j WHERE j.jobStatus = :st",
                Map.of("st", JobStatus.APPROVED)
        );
        long pendingJobs = queryLong(
                "SELECT COUNT(j) FROM Job j WHERE j.jobStatus = :st",
                Map.of("st", JobStatus.PENDING_APPROVAL)
        );
        long totalApplications = queryLong("SELECT COUNT(a) FROM Application a", Map.of());

        long selected = queryLong(
                "SELECT COUNT(DISTINCT a.student.studentId) FROM Application a WHERE a.applicationStatus = :st",
                Map.of("st", ApplicationStatus.SELECTED)
        );
        long offered = queryLong(
                "SELECT COUNT(DISTINCT a.student.studentId) FROM Application a WHERE a.applicationStatus = :st",
                Map.of("st", ApplicationStatus.OFFERED)
        );
        long accepted = queryLong(
                "SELECT COUNT(DISTINCT a.student.studentId) FROM Application a WHERE a.applicationStatus = :st",
                Map.of("st", ApplicationStatus.ACCEPTED)
        );
        long placedStudents = queryLong("""
                SELECT COUNT(DISTINCT a.student.studentId) FROM Application a
                WHERE a.applicationStatus IN :statuses
                """,
                Map.of("statuses", List.of(ApplicationStatus.SELECTED, ApplicationStatus.OFFERED, ApplicationStatus.ACCEPTED))
        );

        return DashboardAnalyticsResponse.builder()
                .totalRegisteredStudents(registeredStudents)
                .totalStudentProfiles(totalProfiles)
                .completeStudentProfiles(completeProfiles)
                .totalCompanies(totalCompanies)
                .approvedCompanies(approvedCompanies)
                .pendingCompanies(pendingCompanies)
                .totalActiveJobs(activeJobs)
                .pendingApprovalJobs(pendingJobs)
                .totalApplications(totalApplications)
                .selectedStudents(selected)
                .offeredStudents(offered)
                .acceptedOffers(accepted)
                .placementPercentage(pct(placedStudents, totalProfiles))
                .build();
    }

    @Transactional(readOnly = true)
    public List<BranchStatsResponse> getBranchWiseStats(String branchFilter) {
        String filter = (branchFilter != null && !branchFilter.isBlank()) ? branchFilter.trim() : null;

        String totalJpql = filter == null
                ? "SELECT COALESCE(s.branch, 'Unassigned'), COUNT(s.studentId) FROM Student s GROUP BY COALESCE(s.branch, 'Unassigned') ORDER BY COALESCE(s.branch, 'Unassigned')"
                : "SELECT COALESCE(s.branch, 'Unassigned'), COUNT(s.studentId) FROM Student s WHERE LOWER(s.branch) = LOWER(:branch) GROUP BY COALESCE(s.branch, 'Unassigned') ORDER BY COALESCE(s.branch, 'Unassigned')";
        var totalQuery = em.createQuery(totalJpql, Object[].class);
        if (filter != null) totalQuery.setParameter("branch", filter);
        List<Object[]> totals = totalQuery.getResultList();

        String placedJpql = filter == null
                ? "SELECT COALESCE(a.student.branch, 'Unassigned'), COUNT(DISTINCT a.student.studentId) FROM Application a WHERE a.applicationStatus IN :statuses GROUP BY COALESCE(a.student.branch, 'Unassigned')"
                : "SELECT COALESCE(a.student.branch, 'Unassigned'), COUNT(DISTINCT a.student.studentId) FROM Application a WHERE a.applicationStatus IN :statuses AND LOWER(a.student.branch) = LOWER(:branch) GROUP BY COALESCE(a.student.branch, 'Unassigned')";
        var placedQuery = em.createQuery(placedJpql, Object[].class)
                .setParameter("statuses", List.of(ApplicationStatus.SELECTED, ApplicationStatus.OFFERED, ApplicationStatus.ACCEPTED));
        if (filter != null) placedQuery.setParameter("branch", filter);
        List<Object[]> placedRows = placedQuery.getResultList();

        Map<String, Long> placedByBranch = new LinkedHashMap<>();
        for (Object[] row : placedRows) {
            placedByBranch.put((String) row[0], (Long) row[1]);
        }

        List<BranchStatsResponse> result = new ArrayList<>();
        for (Object[] row : totals) {
            String branch = (String) row[0];
            long total = (Long) row[1];
            long placed = placedByBranch.getOrDefault(branch, 0L);
            result.add(BranchStatsResponse.builder()
                    .branch(branch)
                    .totalStudents(total)
                    .placedStudents(placed)
                    .placementPercentage(pct(placed, total))
                    .build());
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<CompanyStatsResponse> getCompanyWiseStats() {
        List<Object[]> rows = em.createQuery("""
                SELECT c.companyId, c.companyName, c.industry,
                       COUNT(DISTINCT j.jobId),
                       COUNT(a.applicationId),
                       SUM(CASE WHEN a.applicationStatus = :sel THEN 1 ELSE 0 END),
                       SUM(CASE WHEN a.applicationStatus = :off THEN 1 ELSE 0 END),
                       SUM(CASE WHEN a.applicationStatus = :acc THEN 1 ELSE 0 END)
                FROM Company c
                LEFT JOIN Job j ON j.company.companyId = c.companyId
                LEFT JOIN Application a ON a.job.jobId = j.jobId
                GROUP BY c.companyId, c.companyName, c.industry
                ORDER BY COUNT(a.applicationId) DESC, c.companyName ASC
                """, Object[].class)
                .setParameter("sel", ApplicationStatus.SELECTED)
                .setParameter("off", ApplicationStatus.OFFERED)
                .setParameter("acc", ApplicationStatus.ACCEPTED)
                .getResultList();

        return rows.stream().map(r -> CompanyStatsResponse.builder()
                .companyId((Long) r[0])
                .companyName((String) r[1])
                .industry((String) r[2])
                .totalJobs(r[3] != null ? ((Number) r[3]).longValue() : 0L)
                .totalApplications(r[4] != null ? ((Number) r[4]).longValue() : 0L)
                .selectedCount(r[5] != null ? ((Number) r[5]).longValue() : 0L)
                .offeredCount(r[6] != null ? ((Number) r[6]).longValue() : 0L)
                .acceptedCount(r[7] != null ? ((Number) r[7]).longValue() : 0L)
                .build()).toList();
    }

    @Transactional(readOnly = true)
    public List<FunnelStageResponse> getRecruitmentFunnel() {
        List<Object[]> rows = em.createQuery("""
                SELECT a.applicationStatus, COUNT(a.applicationId)
                FROM Application a
                GROUP BY a.applicationStatus
                """, Object[].class).getResultList();

        Map<ApplicationStatus, Long> counts = new LinkedHashMap<>();
        for (ApplicationStatus st : ApplicationStatus.values()) {
            counts.put(st, 0L);
        }
        for (Object[] r : rows) {
            counts.put((ApplicationStatus) r[0], (Long) r[1]);
        }
        return counts.entrySet().stream()
                .map(e -> FunnelStageResponse.builder().stage(e.getKey().name()).count(e.getValue()).build())
                .toList();
    }

    @Transactional(readOnly = true)
    public List<JobStatsResponse> getJobStatistics() {
        List<Object[]> rows = em.createQuery("""
                SELECT j.jobId, j.jobTitle, j.company.companyName, j.jobStatus, j.salaryPackage,
                       COUNT(a.applicationId),
                       SUM(CASE WHEN a.applicationStatus = :sh THEN 1 ELSE 0 END),
                       SUM(CASE WHEN a.applicationStatus IN :placed THEN 1 ELSE 0 END)
                FROM Job j
                LEFT JOIN Application a ON a.job.jobId = j.jobId
                GROUP BY j.jobId, j.jobTitle, j.company.companyName, j.jobStatus, j.salaryPackage
                ORDER BY COUNT(a.applicationId) DESC, j.jobTitle ASC
                """, Object[].class)
                .setParameter("sh", ApplicationStatus.SHORTLISTED)
                .setParameter("placed", List.of(ApplicationStatus.SELECTED, ApplicationStatus.OFFERED, ApplicationStatus.ACCEPTED))
                .getResultList();

        return rows.stream().map(r -> JobStatsResponse.builder()
                .jobId((Long) r[0])
                .jobTitle((String) r[1])
                .companyName((String) r[2])
                .jobStatus((JobStatus) r[3])
                .salaryPackage((BigDecimal) r[4])
                .totalApplications(r[5] != null ? ((Number) r[5]).longValue() : 0L)
                .shortlistedCount(r[6] != null ? ((Number) r[6]).longValue() : 0L)
                .selectedOrOfferedCount(r[7] != null ? ((Number) r[7]).longValue() : 0L)
                .build()).toList();
    }

    private long queryLong(String jpql, Map<String, Object> params) {
        var q = em.createQuery(jpql, Long.class);
        params.forEach(q::setParameter);
        Long val = q.getSingleResult();
        return val != null ? val : 0L;
    }

    private double pct(long part, long total) {
        if (total == 0) return 0.0;
        return BigDecimal.valueOf((part * 100.0) / total)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
