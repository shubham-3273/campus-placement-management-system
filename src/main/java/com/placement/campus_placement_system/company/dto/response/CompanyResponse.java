package com.placement.campus_placement_system.company.dto.response;

import com.placement.campus_placement_system.company.enums.CompanyStatus;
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
public class CompanyResponse {

    private Long companyId;
    private String companyName;
    private String industry;
    private String description;
    private String website;
    private String location;
    private String companyEmail;
    private String contactNumber;
    private CompanyStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
