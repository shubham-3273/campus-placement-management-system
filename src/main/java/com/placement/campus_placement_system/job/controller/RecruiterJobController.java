package com.placement.campus_placement_system.job.controller;

import com.placement.campus_placement_system.config.SecurityUtils;
import com.placement.campus_placement_system.job.dto.request.JobRequest;
import com.placement.campus_placement_system.job.dto.response.JobResponse;
import com.placement.campus_placement_system.job.enums.JobStatus;
import com.placement.campus_placement_system.job.service.JobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recruiter/jobs")
@RequiredArgsConstructor
public class RecruiterJobController {

    private final JobService jobService;

    @PostMapping
    public ResponseEntity<JobResponse> create(@Valid @RequestBody JobRequest request, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(jobService.createJob(SecurityUtils.getCurrentUserId(auth), request));
    }

    @GetMapping
    public ResponseEntity<Page<JobResponse>> list(
            @RequestParam(required = false) JobStatus status,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            Authentication auth
    ) {
        return ResponseEntity.ok(jobService.getRecruiterJobs(SecurityUtils.getCurrentUserId(auth), status, pageable));
    }

    @GetMapping("/{jobId}")
    public ResponseEntity<JobResponse> getById(@PathVariable Long jobId, Authentication auth) {
        return ResponseEntity.ok(jobService.getRecruiterJobById(SecurityUtils.getCurrentUserId(auth), jobId));
    }

    @PutMapping("/{jobId}")
    public ResponseEntity<JobResponse> update(
            @PathVariable Long jobId,
            @Valid @RequestBody JobRequest request,
            Authentication auth
    ) {
        return ResponseEntity.ok(jobService.updateJob(SecurityUtils.getCurrentUserId(auth), jobId, request));
    }

    @PatchMapping("/{jobId}/submit")
    public ResponseEntity<JobResponse> submit(@PathVariable Long jobId, Authentication auth) {
        return ResponseEntity.ok(jobService.submitJobForApproval(SecurityUtils.getCurrentUserId(auth), jobId));
    }
}
