package com.placement.campus_placement_system.job.controller;

import com.placement.campus_placement_system.job.dto.response.JobResponse;
import com.placement.campus_placement_system.job.enums.JobType;
import com.placement.campus_placement_system.job.service.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/student/jobs")
@RequiredArgsConstructor
public class StudentJobController {

    private final JobService jobService;

    @GetMapping
    public ResponseEntity<Page<JobResponse>> listApproved(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) JobType jobType,
            @RequestParam(required = false) String branch,
            @PageableDefault(size = 20, sort = "applicationDeadline", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return ResponseEntity.ok(jobService.getApprovedJobsForStudents(search, jobType, branch, pageable));
    }

    @GetMapping("/{jobId}")
    public ResponseEntity<JobResponse> getApprovedById(@PathVariable Long jobId) {
        return ResponseEntity.ok(jobService.getApprovedJobById(jobId));
    }
}
