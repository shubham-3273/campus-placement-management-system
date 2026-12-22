package com.placement.campus_placement_system.recruitment.controller;

import com.placement.campus_placement_system.recruitment.dto.response.RecruitmentOverviewResponse;
import com.placement.campus_placement_system.recruitment.service.RecruitmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tpo/recruitment")
@RequiredArgsConstructor
public class TpoRecruitmentController {

    private final RecruitmentService recruitmentService;

    @GetMapping("/overview")
    public ResponseEntity<RecruitmentOverviewResponse> getOverview() {
        return ResponseEntity.ok(recruitmentService.getTpoOverview());
    }
}
