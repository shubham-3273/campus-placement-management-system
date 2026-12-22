package com.placement.campus_placement_system.company.controller;

import com.placement.campus_placement_system.company.dto.request.CompanyRequest;
import com.placement.campus_placement_system.company.dto.request.CompanyStatusUpdateRequest;
import com.placement.campus_placement_system.company.dto.request.CreateRecruiterRequest;
import com.placement.campus_placement_system.company.dto.response.CompanyResponse;
import com.placement.campus_placement_system.company.dto.response.RecruiterCompanyResponse;
import com.placement.campus_placement_system.company.enums.CompanyStatus;
import com.placement.campus_placement_system.company.service.CompanyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * TPO endpoints for managing hiring companies, verification statuses, and recruiter onboarding.
 */
@RestController
@RequestMapping("/api/tpo/companies")
@RequiredArgsConstructor
public class TpoCompanyController {

    private final CompanyService companyService;

    @PostMapping
    public ResponseEntity<CompanyResponse> createCompany(@Valid @RequestBody CompanyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(companyService.createCompany(request));
    }

    @GetMapping
    public ResponseEntity<Page<CompanyResponse>> getAllCompanies(
            @RequestParam(required = false) CompanyStatus status,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(companyService.getAllCompanies(status, search, pageable));
    }

    @GetMapping("/{companyId}")
    public ResponseEntity<CompanyResponse> getCompanyById(@PathVariable Long companyId) {
        return ResponseEntity.ok(companyService.getCompanyById(companyId));
    }

    @PutMapping("/{companyId}")
    public ResponseEntity<CompanyResponse> updateCompany(
            @PathVariable Long companyId,
            @Valid @RequestBody CompanyRequest request
    ) {
        return ResponseEntity.ok(companyService.updateCompany(companyId, request));
    }

    @PatchMapping("/{companyId}/status")
    public ResponseEntity<CompanyResponse> updateCompanyStatus(
            @PathVariable Long companyId,
            @Valid @RequestBody CompanyStatusUpdateRequest request
    ) {
        return ResponseEntity.ok(companyService.updateCompanyStatus(companyId, request.getStatus()));
    }

    @PostMapping("/{companyId}/recruiters")
    public ResponseEntity<RecruiterCompanyResponse> createRecruiterForCompany(
            @PathVariable Long companyId,
            @Valid @RequestBody CreateRecruiterRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(companyService.createRecruiterForCompany(companyId, request));
    }

    @GetMapping("/{companyId}/recruiters")
    public ResponseEntity<List<RecruiterCompanyResponse>> getCompanyRecruiters(@PathVariable Long companyId) {
        return ResponseEntity.ok(companyService.getRecruitersByCompany(companyId));
    }
}
