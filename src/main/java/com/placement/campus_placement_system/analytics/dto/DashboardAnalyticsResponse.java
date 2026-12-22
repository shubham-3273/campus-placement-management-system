package com.placement.campus_placement_system.analytics.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardAnalyticsResponse {

    private long totalRegisteredStudents;
    private long totalStudentProfiles;
    private long completeStudentProfiles;
    private long totalCompanies;
    private long approvedCompanies;
    private long pendingCompanies;
    private long totalActiveJobs;
    private long pendingApprovalJobs;
    private long totalApplications;
    private long selectedStudents;
    private long offeredStudents;
    private long acceptedOffers;
    private double placementPercentage;
}
