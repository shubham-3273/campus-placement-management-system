package com.placement.campus_placement_system.student.controller;

import com.placement.campus_placement_system.student.dto.response.StudentProfileResponse;
import com.placement.campus_placement_system.student.entity.Student;
import com.placement.campus_placement_system.student.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/**
 * TPO endpoints for browsing and filtering registered student placement profiles.
 */
@RestController
@RequestMapping("/api/tpo/students")
@RequiredArgsConstructor
public class TpoStudentController {

    private final StudentRepository studentRepository;

    @GetMapping
    @Transactional(readOnly = true)
    public ResponseEntity<Page<StudentProfileResponse>> listStudents(
            @RequestParam(required = false) String branch,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        String cleanBranch = (branch != null && !branch.isBlank()) ? branch.trim() : null;
        String cleanSearch = (search != null && !search.isBlank()) ? search.trim() : null;
        return ResponseEntity.ok(studentRepository.searchStudents(cleanBranch, cleanSearch, pageable)
                .map(this::toResponse));
    }

    private StudentProfileResponse toResponse(Student s) {
        return StudentProfileResponse.builder()
                .studentId(s.getStudentId())
                .userId(s.getUser().getUserId())
                .name(s.getUser().getName())
                .email(s.getUser().getEmail())
                .rollNumber(s.getRollNumber())
                .phoneNumber(s.getPhoneNumber())
                .branch(s.getBranch())
                .graduationYear(s.getGraduationYear())
                .cgpa(s.getCgpa())
                .activeBacklogs(s.getActiveBacklogs())
                .dateOfBirth(s.getDateOfBirth())
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .build();
    }
}
