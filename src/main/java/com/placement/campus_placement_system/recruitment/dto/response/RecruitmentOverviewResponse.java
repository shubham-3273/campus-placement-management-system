package com.placement.campus_placement_system.recruitment.dto.response;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecruitmentOverviewResponse {

    private long totalRounds;
    private long scheduledRounds;
    private long inProgressRounds;
    private long completedRounds;
    private long totalEvaluations;
    private long passedCount;
    private long failedCount;
    private long shortlistedCount;
    private List<RecruitmentRoundResponse> rounds;
}
