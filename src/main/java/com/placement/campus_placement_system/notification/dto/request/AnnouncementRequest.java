package com.placement.campus_placement_system.notification.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnnouncementRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 200)
    private String title;

    @NotBlank(message = "Message is required")
    @Size(max = 5000)
    private String message;

    @Builder.Default
    @Pattern(regexp = "ALL|STUDENT|RECRUITER|TPO", message = "Target role must be ALL, STUDENT, RECRUITER, or TPO")
    private String targetRole = "ALL";
}
