package com.placement.campus_placement_system.analytics.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyStatsResponse {

    private Long companyId;
    private String companyName;
    private String industry;
    private long totalJobs;
    private long totalApplications;
    private long selectedCount;
    private long offeredCount;
    private long acceptedCount;
}
