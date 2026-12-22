package com.placement.campus_placement_system.company.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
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
public class CompanyRequest {

    @NotBlank(message = "Company name is required")
    @Size(min = 2, max = 150, message = "Company name must be between 2 and 150 characters")
    private String companyName;

    @NotBlank(message = "Industry is required")
    @Size(min = 2, max = 100, message = "Industry must be between 2 and 100 characters")
    private String industry;

    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    private String description;

    @Size(max = 255, message = "Website URL must not exceed 255 characters")
    private String website;

    @Size(max = 150, message = "Location must not exceed 150 characters")
    private String location;

    @NotBlank(message = "Company email is required")
    @Email(message = "Company email must be valid")
    @Size(max = 255, message = "Company email must not exceed 255 characters")
    private String companyEmail;

    @Size(max = 25, message = "Contact number must not exceed 25 characters")
    private String contactNumber;
}
