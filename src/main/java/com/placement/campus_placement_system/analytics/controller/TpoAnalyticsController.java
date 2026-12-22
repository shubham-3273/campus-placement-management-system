package com.placement.campus_placement_system.analytics.controller;

import com.placement.campus_placement_system.analytics.dto.*;
import com.placement.campus_placement_system.analytics.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tpo/analytics")
@RequiredArgsConstructor
public class TpoAnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardAnalyticsResponse> dashboard() {
        return ResponseEntity.ok(analyticsService.getDashboardMetrics());
    }

    @GetMapping("/branch-wise")
    public ResponseEntity<List<BranchStatsResponse>> branchWise(@RequestParam(required = false) String branch) {
        return ResponseEntity.ok(analyticsService.getBranchWiseStats(branch));
    }

    @GetMapping("/company-wise")
    public ResponseEntity<List<CompanyStatsResponse>> companyWise() {
        return ResponseEntity.ok(analyticsService.getCompanyWiseStats());
    }

    @GetMapping("/recruitment-funnel")
    public ResponseEntity<List<FunnelStageResponse>> recruitmentFunnel() {
        return ResponseEntity.ok(analyticsService.getRecruitmentFunnel());
    }

    @GetMapping("/job-statistics")
    public ResponseEntity<List<JobStatsResponse>> jobStatistics() {
        return ResponseEntity.ok(analyticsService.getJobStatistics());
    }
}
