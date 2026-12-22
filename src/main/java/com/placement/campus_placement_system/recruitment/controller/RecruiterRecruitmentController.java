package com.placement.campus_placement_system.recruitment.controller;

import com.placement.campus_placement_system.config.SecurityUtils;
import com.placement.campus_placement_system.recruitment.dto.request.RecruitmentRoundRequest;
import com.placement.campus_placement_system.recruitment.dto.request.RoundResultRequest;
import com.placement.campus_placement_system.recruitment.dto.response.ApplicationRoundResponse;
import com.placement.campus_placement_system.recruitment.dto.response.RecruitmentRoundResponse;
import com.placement.campus_placement_system.recruitment.service.RecruitmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recruiter")
@RequiredArgsConstructor
public class RecruiterRecruitmentController {

    private final RecruitmentService recruitmentService;

    @PostMapping("/jobs/{jobId}/rounds")
    public ResponseEntity<RecruitmentRoundResponse> createRound(
            @PathVariable Long jobId,
            @Valid @RequestBody RecruitmentRoundRequest request,
            Authentication auth
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(recruitmentService.createRound(SecurityUtils.getCurrentUserId(auth), jobId, request));
    }

    @GetMapping("/jobs/{jobId}/rounds")
    public ResponseEntity<List<RecruitmentRoundResponse>> listRounds(@PathVariable Long jobId, Authentication auth) {
        return ResponseEntity.ok(recruitmentService.getRoundsForJob(SecurityUtils.getCurrentUserId(auth), jobId));
    }

    @PutMapping("/rounds/{roundId}")
    public ResponseEntity<RecruitmentRoundResponse> updateRound(
            @PathVariable Long roundId,
            @Valid @RequestBody RecruitmentRoundRequest request,
            Authentication auth
    ) {
        return ResponseEntity.ok(recruitmentService.updateRound(SecurityUtils.getCurrentUserId(auth), roundId, request));
    }

    @PostMapping("/rounds/{roundId}/results")
    public ResponseEntity<ApplicationRoundResponse> recordResult(
            @PathVariable Long roundId,
            @Valid @RequestBody RoundResultRequest request,
            Authentication auth
    ) {
        return ResponseEntity.ok(recruitmentService.recordResult(SecurityUtils.getCurrentUserId(auth), roundId, request));
    }

    @GetMapping("/rounds/{roundId}/results")
    public ResponseEntity<List<ApplicationRoundResponse>> getResults(@PathVariable Long roundId, Authentication auth) {
        return ResponseEntity.ok(recruitmentService.getResultsForRound(SecurityUtils.getCurrentUserId(auth), roundId));
    }
}
