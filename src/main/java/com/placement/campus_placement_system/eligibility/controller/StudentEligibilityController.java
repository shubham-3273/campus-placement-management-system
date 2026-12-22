package com.placement.campus_placement_system.eligibility.controller;

import com.placement.campus_placement_system.config.SecurityUtils;
import com.placement.campus_placement_system.eligibility.dto.response.EligibilityCheckResponse;
import com.placement.campus_placement_system.eligibility.service.EligibilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentEligibilityController {

    private final EligibilityService eligibilityService;

    @GetMapping("/jobs/{jobId}/eligibility")
    public ResponseEntity<EligibilityCheckResponse> checkForJob(@PathVariable Long jobId, Authentication auth) {
        return ResponseEntity.ok(
                eligibilityService.checkStudentEligibilityForJob(SecurityUtils.getCurrentUserId(auth), jobId)
        );
    }

    @GetMapping("/eligibility")
    public ResponseEntity<List<EligibilityCheckResponse>> checkAll(Authentication auth) {
        return ResponseEntity.ok(
                eligibilityService.checkStudentEligibilityForAllApprovedJobs(SecurityUtils.getCurrentUserId(auth))
        );
    }
}
