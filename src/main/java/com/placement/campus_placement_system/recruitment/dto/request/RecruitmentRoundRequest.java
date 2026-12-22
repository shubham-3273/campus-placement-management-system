package com.placement.campus_placement_system.recruitment.dto.request;

import com.placement.campus_placement_system.recruitment.enums.RoundStatus;
import com.placement.campus_placement_system.recruitment.enums.RoundType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecruitmentRoundRequest {

    @NotBlank(message = "Round name is required")
    @Size(max = 150)
    private String roundName;

    @NotNull(message = "Round type is required")
    private RoundType roundType;

    @Size(max = 2000)
    private String description;

    @NotNull(message = "Scheduled date/time is required")
    private LocalDateTime scheduledAt;

    @Size(max = 255)
    private String location;

    @Size(max = 500)
    private String meetingLink;

    @NotNull(message = "Round order is required")
    @Min(1)
    private Integer roundOrder;

    private RoundStatus status;
}
