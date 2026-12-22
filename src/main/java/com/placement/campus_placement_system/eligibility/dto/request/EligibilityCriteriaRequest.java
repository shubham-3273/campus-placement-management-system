package com.placement.campus_placement_system.eligibility.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EligibilityCriteriaRequest {

    @NotBlank(message = "Criteria name is required")
    @Size(min = 2, max = 150)
    private String criteriaName;

    @NotNull(message = "Minimum CGPA is required")
    @DecimalMin("0.00")
    @DecimalMax("10.00")
    private BigDecimal minimumCgpa;

    @NotNull(message = "Maximum backlogs is required")
    @Min(0)
    private Integer maximumBacklogs;

    @NotBlank(message = "Eligible branches are required (comma-separated or ALL)")
    @Size(max = 500)
    private String eligibleBranches;

    @Min(1950)
    @Max(2100)
    private Integer graduationYear;

    @Builder.Default
    private Boolean requireCompleteProfile = Boolean.TRUE;

    @Builder.Default
    @Min(0)
    @Max(100)
    private Integer minimumProfileCompletion = 100;

    @Builder.Default
    private Boolean active = Boolean.TRUE;

    @Size(max = 500)
    private String description;
}
