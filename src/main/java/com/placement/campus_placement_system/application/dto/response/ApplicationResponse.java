package com.placement.campus_placement_system.application.dto.response;

import com.placement.campus_placement_system.application.enums.ApplicationStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationResponse {

    private Long applicationId;
    private Long studentId;
    private String studentName;
    private String studentEmail;
    private String rollNumber;
    private String branch;
    private BigDecimal cgpa;
    private Integer activeBacklogs;
    private Long jobId;
    private String jobTitle;
    private Long companyId;
    private String companyName;
    private BigDecimal salaryPackage;
    private LocalDateTime appliedAt;
    private ApplicationStatus applicationStatus;
    private boolean hasResume;
    private String resumeOriginalName;
    private String recruiterRemarks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
