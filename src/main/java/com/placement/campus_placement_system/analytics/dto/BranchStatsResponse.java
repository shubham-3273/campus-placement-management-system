package com.placement.campus_placement_system.analytics.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BranchStatsResponse {

    private String branch;
    private long totalStudents;
    private long placedStudents;
    private double placementPercentage;
}
