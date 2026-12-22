package com.placement.campus_placement_system.company.controller;

import com.placement.campus_placement_system.company.dto.request.CompanyRequest;
import com.placement.campus_placement_system.company.dto.response.CompanyResponse;
import com.placement.campus_placement_system.company.service.CompanyService;
import com.placement.campus_placement_system.config.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Recruiter self-service endpoints for viewing and updating only their own associated company.
 */
@RestController
@RequestMapping("/api/recruiter/company")
@RequiredArgsConstructor
public class RecruiterCompanyController {

    private final CompanyService companyService;

    @GetMapping
    public ResponseEntity<CompanyResponse> getOwnCompany(Authentication authentication) {
        Long recruiterUserId = SecurityUtils.getCurrentUserId(authentication);
        return ResponseEntity.ok(companyService.getRecruiterCompany(recruiterUserId));
    }

    @PutMapping
    public ResponseEntity<CompanyResponse> updateOwnCompany(
            @Valid @RequestBody CompanyRequest request,
            Authentication authentication
    ) {
        Long recruiterUserId = SecurityUtils.getCurrentUserId(authentication);
        return ResponseEntity.ok(companyService.updateRecruiterCompany(recruiterUserId, request));
    }
}
