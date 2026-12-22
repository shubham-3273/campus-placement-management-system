package com.placement.campus_placement_system.student.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Combined response payload containing student profile details and associated user identity information.
 * Never exposes sensitive authentication credentials like passwords.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentProfileResponse {

    private Long studentId;
    private Long userId;
    private String name;
    private String email;
    private String rollNumber;
    private String phoneNumber;
    private String branch;
    private Integer graduationYear;
    private BigDecimal cgpa;
    private Integer activeBacklogs;
    private LocalDate dateOfBirth;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
