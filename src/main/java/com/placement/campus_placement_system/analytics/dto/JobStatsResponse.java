package com.placement.campus_placement_system.analytics.dto;

import com.placement.campus_placement_system.job.enums.JobStatus;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobStatsResponse {

    private Long jobId;
    private String jobTitle;
    private String companyName;
    private JobStatus jobStatus;
    private BigDecimal salaryPackage;
    private long totalApplications;
    private long shortlistedCount;
    private long selectedOrOfferedCount;
}
