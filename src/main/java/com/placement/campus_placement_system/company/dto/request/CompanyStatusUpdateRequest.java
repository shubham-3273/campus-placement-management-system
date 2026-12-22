package com.placement.campus_placement_system.company.dto.request;

import com.placement.campus_placement_system.company.enums.CompanyStatus;
import jakarta.validation.constraints.NotNull;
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
public class CompanyStatusUpdateRequest {

    @NotNull(message = "Company status is required")
    private CompanyStatus status;
}
