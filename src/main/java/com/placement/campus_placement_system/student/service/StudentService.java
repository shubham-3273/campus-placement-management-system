package com.placement.campus_placement_system.student.service;

import com.placement.campus_placement_system.auth.entity.User;
import com.placement.campus_placement_system.auth.enums.Role;
import com.placement.campus_placement_system.auth.repository.UserRepository;
import com.placement.campus_placement_system.exception.DuplicateRollNumberException;
import com.placement.campus_placement_system.exception.ResourceNotFoundException;
import com.placement.campus_placement_system.exception.StudentProfileAlreadyExistsException;
import com.placement.campus_placement_system.student.dto.request.StudentProfileRequest;
import com.placement.campus_placement_system.student.dto.request.StudentProfileUpdateRequest;
import com.placement.campus_placement_system.student.dto.response.ProfileCompletionResponse;
import com.placement.campus_placement_system.student.dto.response.StudentProfileResponse;
import com.placement.campus_placement_system.student.entity.Student;
import com.placement.campus_placement_system.student.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Service managing student placement profile operations, profile completion calculation,
 * and data integrity validations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StudentService {

    private static final int TOTAL_PROFILE_FIELDS = 7;

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    @Transactional
    public StudentProfileResponse createProfile(Long userId, StudentProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if (user.getRole() != Role.STUDENT) {
            throw new AccessDeniedException("Only users with STUDENT role can create a student profile");
        }

        if (studentRepository.existsByUser_UserId(userId)) {
            throw new StudentProfileAlreadyExistsException("A student profile already exists for this account");
        }

        String normalizedRollNumber = request.getRollNumber().trim();
        if (studentRepository.existsByRollNumberIgnoreCase(normalizedRollNumber)) {
            throw new DuplicateRollNumberException("A student with this roll number already exists");
        }

        Student student = Student.builder()
                .user(user)
                .rollNumber(normalizedRollNumber)
                .phoneNumber(cleanString(request.getPhoneNumber()))
                .branch(request.getBranch().trim())
                .graduationYear(request.getGraduationYear())
                .cgpa(request.getCgpa())
                .activeBacklogs(request.getActiveBacklogs())
                .dateOfBirth(request.getDateOfBirth())
                .build();

        Student savedStudent;
        try {
            savedStudent = studentRepository.save(student);
        } catch (DataIntegrityViolationException ex) {
            if (studentRepository.existsByRollNumberIgnoreCase(normalizedRollNumber)) {
                throw new DuplicateRollNumberException("A student with this roll number already exists");
            }
            if (studentRepository.existsByUser_UserId(userId)) {
                throw new StudentProfileAlreadyExistsException("A student profile already exists for this account");
            }
            throw ex;
        }

        log.info("Created student profile id={} for userId={}", savedStudent.getStudentId(), userId);
        return toResponse(savedStudent);
    }

    @Transactional(readOnly = true)
    public StudentProfileResponse getProfile(Long userId) {
        Student student = studentRepository.findWithUserByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        return toResponse(student);
    }

    @Transactional
    public StudentProfileResponse updateProfile(Long userId, StudentProfileUpdateRequest request) {
        Student student = studentRepository.findWithUserByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

        String newRollNumber = request.getRollNumber().trim();
        if (!newRollNumber.equalsIgnoreCase(student.getRollNumber())) {
            if (studentRepository.existsByRollNumberIgnoreCaseAndStudentIdNot(newRollNumber, student.getStudentId())) {
                throw new DuplicateRollNumberException("A student with this roll number already exists");
            }
            student.setRollNumber(newRollNumber);
        }

        student.setPhoneNumber(cleanString(request.getPhoneNumber()));
        student.setBranch(request.getBranch().trim());
        student.setGraduationYear(request.getGraduationYear());
        student.setCgpa(request.getCgpa());
        student.setActiveBacklogs(request.getActiveBacklogs());
        student.setDateOfBirth(request.getDateOfBirth());

        Student updatedStudent = studentRepository.save(student);
        log.info("Updated student profile id={} for userId={}", updatedStudent.getStudentId(), userId);
        return toResponse(updatedStudent);
    }

    @Transactional(readOnly = true)
    public ProfileCompletionResponse getProfileCompletion(Long userId) {
        Student student = studentRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

        List<String> missingFields = new ArrayList<>();

        checkField(student.getRollNumber(), "rollNumber", missingFields);
        checkField(student.getPhoneNumber(), "phoneNumber", missingFields);
        checkField(student.getBranch(), "branch", missingFields);
        checkField(student.getGraduationYear(), "graduationYear", missingFields);
        checkField(student.getCgpa(), "cgpa", missingFields);
        checkField(student.getActiveBacklogs(), "activeBacklogs", missingFields);
        checkField(student.getDateOfBirth(), "dateOfBirth", missingFields);

        int completedFields = TOTAL_PROFILE_FIELDS - missingFields.size();
        int percentage = Math.round(((float) completedFields / (float) TOTAL_PROFILE_FIELDS) * 100.0f);

        return ProfileCompletionResponse.builder()
                .completionPercentage(percentage)
                .totalFields(TOTAL_PROFILE_FIELDS)
                .completedFields(completedFields)
                .missingFields(missingFields)
                .build();
    }

    private void checkField(Object value, String fieldName, List<String> missingFields) {
        if (value == null) {
            missingFields.add(fieldName);
        } else if (value instanceof String s && s.trim().isEmpty()) {
            missingFields.add(fieldName);
        }
    }

    private StudentProfileResponse toResponse(Student student) {
        User user = student.getUser();
        return StudentProfileResponse.builder()
                .studentId(student.getStudentId())
                .userId(user.getUserId())
                .name(user.getName())
                .email(user.getEmail())
                .rollNumber(student.getRollNumber())
                .phoneNumber(student.getPhoneNumber())
                .branch(student.getBranch())
                .graduationYear(student.getGraduationYear())
                .cgpa(student.getCgpa())
                .activeBacklogs(student.getActiveBacklogs())
                .dateOfBirth(student.getDateOfBirth())
                .createdAt(student.getCreatedAt())
                .updatedAt(student.getUpdatedAt())
                .build();
    }

    private String cleanString(String input) {
        if (input == null) {
            return null;
        }
        String trimmed = input.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
