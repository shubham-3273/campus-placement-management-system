package com.placement.campus_placement_system.application.controller;

import com.placement.campus_placement_system.application.dto.response.ApplicationResponse;
import com.placement.campus_placement_system.application.enums.ApplicationStatus;
import com.placement.campus_placement_system.application.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tpo/applications")
@RequiredArgsConstructor
public class TpoApplicationController {

    private final ApplicationService applicationService;

    @GetMapping
    public ResponseEntity<Page<ApplicationResponse>> listAll(
            @RequestParam(required = false) ApplicationStatus status,
            @RequestParam(required = false) String branch,
            @RequestParam(required = false) Long jobId,
            @PageableDefault(size = 20, sort = "appliedAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(applicationService.getAllApplicationsForTpo(status, branch, jobId, pageable));
    }
}
