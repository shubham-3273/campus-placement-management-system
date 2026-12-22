package com.placement.campus_placement_system.student.controller;

import com.placement.campus_placement_system.auth.security.CustomUserDetails;
import com.placement.campus_placement_system.student.dto.request.StudentProfileRequest;
import com.placement.campus_placement_system.student.dto.request.StudentProfileUpdateRequest;
import com.placement.campus_placement_system.student.dto.response.ProfileCompletionResponse;
import com.placement.campus_placement_system.student.dto.response.StudentProfileResponse;
import com.placement.campus_placement_system.student.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for authenticated student profile self-service operations.
 * Extracts user identity securely from the Spring Security {@link Authentication} token.
 */
@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @PostMapping("/profile")
    public ResponseEntity<StudentProfileResponse> createProfile(
            @Valid @RequestBody StudentProfileRequest request,
            Authentication authentication
    ) {
        Long userId = extractUserId(authentication);
        StudentProfileResponse response = studentService.createProfile(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<StudentProfileResponse> getProfile(Authentication authentication) {
        Long userId = extractUserId(authentication);
        StudentProfileResponse response = studentService.getProfile(userId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/profile")
    public ResponseEntity<StudentProfileResponse> updateProfile(
            @Valid @RequestBody StudentProfileUpdateRequest request,
            Authentication authentication
    ) {
        Long userId = extractUserId(authentication);
        StudentProfileResponse response = studentService.updateProfile(userId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile/completion")
    public ResponseEntity<ProfileCompletionResponse> getProfileCompletion(Authentication authentication) {
        Long userId = extractUserId(authentication);
        ProfileCompletionResponse response = studentService.getProfileCompletion(userId);
        return ResponseEntity.ok(response);
    }

    private Long extractUserId(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AuthenticationCredentialsNotFoundException("Authentication is required");
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof CustomUserDetails userDetails) {
            return userDetails.getUserId();
        }
        throw new AuthenticationCredentialsNotFoundException("Invalid authentication principal");
    }
}
