package com.placement.campus_placement_system.job.dto.response;

import com.placement.campus_placement_system.job.enums.JobStatus;
import com.placement.campus_placement_system.job.enums.JobType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobResponse {

    private Long jobId;
    private Long companyId;
    private String companyName;
    private String companyIndustry;
    private String jobTitle;
    private String jobDescription;
    private JobType jobType;
    private String jobLocation;
    private BigDecimal salaryPackage;
    private BigDecimal minimumCgpa;
    private Integer maximumBacklogs;
    private String eligibleBranches;
    private Integer graduationYear;
    private LocalDateTime applicationDeadline;
    private JobStatus jobStatus;
    private String rejectionReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
