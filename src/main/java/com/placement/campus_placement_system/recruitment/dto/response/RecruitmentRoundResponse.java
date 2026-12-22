package com.placement.campus_placement_system.recruitment.dto.response;

import com.placement.campus_placement_system.recruitment.enums.RoundStatus;
import com.placement.campus_placement_system.recruitment.enums.RoundType;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecruitmentRoundResponse {

    private Long roundId;
    private Long jobId;
    private String jobTitle;
    private String companyName;
    private String roundName;
    private RoundType roundType;
    private String description;
    private LocalDateTime scheduledAt;
    private String location;
    private String meetingLink;
    private Integer roundOrder;
    private RoundStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
