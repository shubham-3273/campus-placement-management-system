package com.placement.campus_placement_system.student.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Request payload for creating the authenticated student's profile.
 * Does not accept userId, which is securely resolved from the SecurityContext.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentProfileRequest {

    @NotBlank(message = "Roll number cannot be blank")
    @Size(min = 2, max = 50, message = "Roll number must be between 2 and 50 characters")
    private String rollNumber;

    @Pattern(
            regexp = "^$|^[+0-9\\-\\s()]{7,20}$",
            message = "Phone number must follow a valid format"
    )
    private String phoneNumber;

    @NotBlank(message = "Branch cannot be blank")
    @Size(min = 2, max = 100, message = "Branch must be between 2 and 100 characters")
    private String branch;

    @Min(value = 1950, message = "Graduation year must be a reasonable year")
    @Max(value = 2100, message = "Graduation year must be a reasonable year")
    private Integer graduationYear;

    @DecimalMin(value = "0.00", message = "CGPA must be between 0.00 and 10.00")
    @DecimalMax(value = "10.00", message = "CGPA must be between 0.00 and 10.00")
    @Digits(integer = 2, fraction = 2, message = "CGPA can have up to 2 decimal places")
    private BigDecimal cgpa;

    @Min(value = 0, message = "Active backlogs cannot be negative")
    private Integer activeBacklogs;

    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;
}
