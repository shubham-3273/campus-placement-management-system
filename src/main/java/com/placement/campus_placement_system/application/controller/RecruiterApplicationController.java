package com.placement.campus_placement_system.application.controller;

import com.placement.campus_placement_system.application.dto.request.UpdateApplicationStatusRequest;
import com.placement.campus_placement_system.application.dto.response.ApplicationResponse;
import com.placement.campus_placement_system.application.enums.ApplicationStatus;
import com.placement.campus_placement_system.application.service.ApplicationService;
import com.placement.campus_placement_system.config.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recruiter")
@RequiredArgsConstructor
public class RecruiterApplicationController {

    private final ApplicationService applicationService;

    @GetMapping("/jobs/{jobId}/applications")
    public ResponseEntity<Page<ApplicationResponse>> listApplicants(
            @PathVariable Long jobId,
            @RequestParam(required = false) ApplicationStatus status,
            @PageableDefault(size = 20, sort = "appliedAt", direction = Sort.Direction.DESC) Pageable pageable,
            Authentication auth
    ) {
        return ResponseEntity.ok(
                applicationService.getJobApplicationsForRecruiter(SecurityUtils.getCurrentUserId(auth), jobId, status, pageable)
        );
    }

    @PatchMapping("/applications/{applicationId}/status")
    public ResponseEntity<ApplicationResponse> updateStatus(
            @PathVariable Long applicationId,
            @Valid @RequestBody UpdateApplicationStatusRequest request,
            Authentication auth
    ) {
        return ResponseEntity.ok(
                applicationService.updateApplicationStatus(SecurityUtils.getCurrentUserId(auth), applicationId, request)
        );
    }
}
