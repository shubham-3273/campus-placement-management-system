package com.placement.campus_placement_system.recruitment.dto.response;

import com.placement.campus_placement_system.recruitment.enums.RoundResult;
import com.placement.campus_placement_system.recruitment.enums.RoundType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationRoundResponse {

    private Long applicationRoundId;
    private Long applicationId;
    private String studentName;
    private String rollNumber;
    private Long roundId;
    private String roundName;
    private RoundType roundType;
    private Integer roundOrder;
    private LocalDateTime scheduledAt;
    private String location;
    private String meetingLink;
    private RoundResult result;
    private BigDecimal marks;
    private String feedback;
    private LocalDateTime evaluatedAt;
}
