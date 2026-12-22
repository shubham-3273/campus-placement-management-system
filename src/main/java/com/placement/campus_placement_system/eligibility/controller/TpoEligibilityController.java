package com.placement.campus_placement_system.eligibility.controller;

import com.placement.campus_placement_system.eligibility.dto.request.EligibilityCriteriaRequest;
import com.placement.campus_placement_system.eligibility.dto.response.EligibilityCriteriaResponse;
import com.placement.campus_placement_system.eligibility.service.EligibilityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tpo/eligibility/criteria")
@RequiredArgsConstructor
public class TpoEligibilityController {

    private final EligibilityService eligibilityService;

    @PostMapping
    public ResponseEntity<EligibilityCriteriaResponse> create(@Valid @RequestBody EligibilityCriteriaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eligibilityService.createCriteria(request));
    }

    @PutMapping("/{criteriaId}")
    public ResponseEntity<EligibilityCriteriaResponse> update(
            @PathVariable Long criteriaId,
            @Valid @RequestBody EligibilityCriteriaRequest request
    ) {
        return ResponseEntity.ok(eligibilityService.updateCriteria(criteriaId, request));
    }

    @GetMapping
    public ResponseEntity<List<EligibilityCriteriaResponse>> listAll() {
        return ResponseEntity.ok(eligibilityService.getAllCriteria());
    }
}
