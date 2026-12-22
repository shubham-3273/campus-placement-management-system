package com.placement.campus_placement_system.analytics.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FunnelStageResponse {

    private String stage;
    private long count;
}
