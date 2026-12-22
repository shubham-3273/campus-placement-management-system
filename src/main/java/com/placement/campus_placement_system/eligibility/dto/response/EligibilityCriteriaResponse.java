package com.placement.campus_placement_system.eligibility.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EligibilityCriteriaResponse {

    private Long criteriaId;
    private String criteriaName;
    private BigDecimal minimumCgpa;
    private Integer maximumBacklogs;
    private String eligibleBranches;
    private Integer graduationYear;
    private Boolean requireCompleteProfile;
    private Integer minimumProfileCompletion;
    private Boolean active;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
