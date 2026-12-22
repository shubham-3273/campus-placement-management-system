package com.placement.campus_placement_system.eligibility.dto.response;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EligibilityCheckResponse {

    private Long jobId;
    private String jobTitle;
    private String companyName;
    private boolean eligible;
    private int profileCompletionPercentage;
    private List<String> missingFields;
    private List<String> reasons;
}
