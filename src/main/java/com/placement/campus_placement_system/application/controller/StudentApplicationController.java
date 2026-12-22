package com.placement.campus_placement_system.application.controller;

import com.placement.campus_placement_system.application.dto.request.OfferResponseRequest;
import com.placement.campus_placement_system.application.dto.response.ApplicationResponse;
import com.placement.campus_placement_system.application.service.ApplicationService;
import com.placement.campus_placement_system.config.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentApplicationController {

    private final ApplicationService applicationService;

    @PostMapping(value = "/jobs/{jobId}/apply", consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.ALL_VALUE})
    public ResponseEntity<ApplicationResponse> applyJson(@PathVariable Long jobId, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(applicationService.applyForJob(SecurityUtils.getCurrentUserId(auth), jobId, null));
    }

    @PostMapping(value = "/jobs/{jobId}/apply", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApplicationResponse> applyWithResume(
            @PathVariable Long jobId,
            @RequestPart(value = "resume", required = false) MultipartFile resume,
            Authentication auth
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(applicationService.applyForJob(SecurityUtils.getCurrentUserId(auth), jobId, resume));
    }

    @PostMapping(value = "/applications/{applicationId}/resume", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApplicationResponse> uploadResume(
            @PathVariable Long applicationId,
            @RequestPart("resume") MultipartFile resume,
            Authentication auth
    ) {
        return ResponseEntity.ok(
                applicationService.uploadResume(SecurityUtils.getCurrentUserId(auth), applicationId, resume)
        );
    }

    @GetMapping("/applications")
    public ResponseEntity<Page<ApplicationResponse>> listOwn(
            @PageableDefault(size = 20, sort = "appliedAt", direction = Sort.Direction.DESC) Pageable pageable,
            Authentication auth
    ) {
        return ResponseEntity.ok(applicationService.getStudentApplications(SecurityUtils.getCurrentUserId(auth), pageable));
    }

    @GetMapping("/applications/{applicationId}")
    public ResponseEntity<ApplicationResponse> getOwn(@PathVariable Long applicationId, Authentication auth) {
        return ResponseEntity.ok(
                applicationService.getStudentApplicationById(SecurityUtils.getCurrentUserId(auth), applicationId)
        );
    }

    @PatchMapping("/applications/{applicationId}/offer-response")
    public ResponseEntity<ApplicationResponse> respondOffer(
            @PathVariable Long applicationId,
            @Valid @RequestBody OfferResponseRequest request,
            Authentication auth
    ) {
        return ResponseEntity.ok(
                applicationService.respondToOffer(SecurityUtils.getCurrentUserId(auth), applicationId, request.getAccept())
        );
    }
}
