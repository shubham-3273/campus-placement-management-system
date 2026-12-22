package com.placement.campus_placement_system.recruitment.controller;

import com.placement.campus_placement_system.config.SecurityUtils;
import com.placement.campus_placement_system.recruitment.dto.response.ApplicationRoundResponse;
import com.placement.campus_placement_system.recruitment.dto.response.RecruitmentRoundResponse;
import com.placement.campus_placement_system.recruitment.service.RecruitmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentRecruitmentController {

    private final RecruitmentService recruitmentService;

    @GetMapping("/applications/{applicationId}/rounds")
    public ResponseEntity<List<ApplicationRoundResponse>> getApplicationRounds(
            @PathVariable Long applicationId,
            Authentication auth
    ) {
        return ResponseEntity.ok(
                recruitmentService.getStudentApplicationRounds(SecurityUtils.getCurrentUserId(auth), applicationId)
        );
    }

    @GetMapping("/rounds/schedule")
    public ResponseEntity<List<RecruitmentRoundResponse>> getSchedule(Authentication auth) {
        return ResponseEntity.ok(recruitmentService.getStudentSchedule(SecurityUtils.getCurrentUserId(auth)));
    }
}
