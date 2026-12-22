package com.placement.campus_placement_system.job.dto.request;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobRejectRequest {

    @Size(max = 500, message = "Rejection reason must not exceed 500 characters")
    private String reason;
}
