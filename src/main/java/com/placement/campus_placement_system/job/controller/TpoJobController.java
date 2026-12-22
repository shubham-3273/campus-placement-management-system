package com.placement.campus_placement_system.job.controller;

import com.placement.campus_placement_system.job.dto.request.JobRejectRequest;
import com.placement.campus_placement_system.job.dto.response.JobResponse;
import com.placement.campus_placement_system.job.enums.JobStatus;
import com.placement.campus_placement_system.job.service.JobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tpo/jobs")
@RequiredArgsConstructor
public class TpoJobController {

    private final JobService jobService;

    @GetMapping
    public ResponseEntity<Page<JobResponse>> listAll(
            @RequestParam(required = false) JobStatus status,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(jobService.getAllJobsForTpo(status, search, pageable));
    }

    @GetMapping("/pending")
    public ResponseEntity<Page<JobResponse>> listPending(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return ResponseEntity.ok(jobService.getPendingJobsForTpo(pageable));
    }

    @PatchMapping("/{jobId}/approve")
    public ResponseEntity<JobResponse> approve(@PathVariable Long jobId) {
        return ResponseEntity.ok(jobService.approveJob(jobId));
    }

    @PatchMapping("/{jobId}/reject")
    public ResponseEntity<JobResponse> reject(
            @PathVariable Long jobId,
            @Valid @RequestBody(required = false) JobRejectRequest request
    ) {
        String reason = request != null ? request.getReason() : null;
        return ResponseEntity.ok(jobService.rejectJob(jobId, reason));
    }

    @PatchMapping("/{jobId}/close")
    public ResponseEntity<JobResponse> close(@PathVariable Long jobId) {
        return ResponseEntity.ok(jobService.closeJob(jobId));
    }
}
