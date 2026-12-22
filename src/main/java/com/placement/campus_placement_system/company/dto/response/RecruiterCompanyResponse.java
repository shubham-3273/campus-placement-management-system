package com.placement.campus_placement_system.company.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecruiterCompanyResponse {

    private Long recruiterCompanyId;
    private Long userId;
    private String recruiterName;
    private String recruiterEmail;
    private Long companyId;
    private String companyName;
    private String designation;
    private LocalDateTime createdAt;
}
