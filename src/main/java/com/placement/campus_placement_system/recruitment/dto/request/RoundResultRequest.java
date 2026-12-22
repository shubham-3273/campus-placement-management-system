package com.placement.campus_placement_system.recruitment.dto.request;

import com.placement.campus_placement_system.recruitment.enums.RoundResult;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoundResultRequest {

    @NotNull(message = "Application ID is required")
    private Long applicationId;

    @NotNull(message = "Round result is required")
    private RoundResult result;

    private BigDecimal marks;

    @Size(max = 2000)
    private String feedback;
}
