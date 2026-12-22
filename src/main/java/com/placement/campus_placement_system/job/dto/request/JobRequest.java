package com.placement.campus_placement_system.job.dto.request;

import com.placement.campus_placement_system.job.enums.JobType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
public class JobRequest {

    @NotBlank(message = "Job title is required")
    @Size(min = 3, max = 150, message = "Job title must be between 3 and 150 characters")
    private String jobTitle;

    @NotBlank(message = "Job description is required")
    @Size(min = 10, max = 10000, message = "Job description must be between 10 and 10000 characters")
    private String jobDescription;

    @NotNull(message = "Job type is required")
    private JobType jobType;

    @NotBlank(message = "Job location is required")
    @Size(max = 150, message = "Job location must not exceed 150 characters")
    private String jobLocation;

    @NotNull(message = "Salary package is required")
    @DecimalMin(value = "0.01", message = "Salary package must be greater than zero")
    @Digits(integer = 10, fraction = 2, message = "Invalid salary package format")
    private BigDecimal salaryPackage;

    @NotNull(message = "Minimum CGPA is required")
    @DecimalMin(value = "0.00", message = "Minimum CGPA must be between 0.00 and 10.00")
    @DecimalMax(value = "10.00", message = "Minimum CGPA must be between 0.00 and 10.00")
    @Digits(integer = 2, fraction = 2, message = "Minimum CGPA can have up to 2 decimal places")
    private BigDecimal minimumCgpa;

    @NotNull(message = "Maximum backlogs is required")
    @Min(value = 0, message = "Maximum backlogs cannot be negative")
    private Integer maximumBacklogs;

    @NotBlank(message = "Eligible branches are required (comma-separated or ALL)")
    @Size(max = 500, message = "Eligible branches must not exceed 500 characters")
    private String eligibleBranches;

    @NotNull(message = "Graduation year is required")
    @Min(value = 1950, message = "Graduation year must be reasonable")
    @Max(value = 2100, message = "Graduation year must be reasonable")
    private Integer graduationYear;

    @NotNull(message = "Application deadline is required")
    @Future(message = "Application deadline must be in the future")
    private LocalDateTime applicationDeadline;
}
