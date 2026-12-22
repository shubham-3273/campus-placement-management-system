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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private StudentService studentService;

    private User studentUser;
    private User tpoUser;

    @BeforeEach
    void setUp() {
        studentUser = User.builder()
                .userId(1L)
                .name("Alex Hunter")
                .email("alex@example.com")
                .password("$2a$10$encoded")
                .role(Role.STUDENT)
                .active(true)
                .build();

        tpoUser = User.builder()
                .userId(2L)
                .name("TPO Officer")
                .email("tpo@example.com")
                .password("$2a$10$encoded")
                .role(Role.TPO)
                .active(true)
                .build();
    }

    @Test
    void createProfile_shouldSucceedForValidStudent() {
        StudentProfileRequest request = StudentProfileRequest.builder()
                .rollNumber("CS2026001")
                .phoneNumber("+1234567890")
                .branch("Computer Science")
                .graduationYear(2026)
                .cgpa(new BigDecimal("8.75"))
                .activeBacklogs(0)
                .dateOfBirth(LocalDate.of(2003, 5, 14))
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(studentUser));
        when(studentRepository.existsByUser_UserId(1L)).thenReturn(false);
        when(studentRepository.existsByRollNumberIgnoreCase("CS2026001")).thenReturn(false);
        when(studentRepository.save(any(Student.class))).thenAnswer(invocation -> {
            Student s = invocation.getArgument(0);
            s.setStudentId(10L);
            return s;
        });

        StudentProfileResponse response = studentService.createProfile(1L, request);

        assertThat(response.getStudentId()).isEqualTo(10L);
        assertThat(response.getUserId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("Alex Hunter");
        assertThat(response.getEmail()).isEqualTo("alex@example.com");
        assertThat(response.getRollNumber()).isEqualTo("CS2026001");
        assertThat(response.getCgpa()).isEqualTo(new BigDecimal("8.75"));
    }

    @Test
    void createProfile_shouldRejectNonStudentRole() {
        StudentProfileRequest request = StudentProfileRequest.builder()
                .rollNumber("TPO001")
                .branch("Admin")
                .build();

        when(userRepository.findById(2L)).thenReturn(Optional.of(tpoUser));

        assertThatThrownBy(() -> studentService.createProfile(2L, request))
                .isInstanceOf(AccessDeniedException.class);
        verifyNoInteractions(studentRepository);
    }

    @Test
    void createProfile_shouldRejectDuplicateProfile() {
        StudentProfileRequest request = StudentProfileRequest.builder()
                .rollNumber("CS2026001")
                .branch("Computer Science")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(studentUser));
        when(studentRepository.existsByUser_UserId(1L)).thenReturn(true);

        assertThatThrownBy(() -> studentService.createProfile(1L, request))
                .isInstanceOf(StudentProfileAlreadyExistsException.class);
    }

    @Test
    void createProfile_shouldRejectDuplicateRollNumber() {
        StudentProfileRequest request = StudentProfileRequest.builder()
                .rollNumber("CS2026001")
                .branch("Computer Science")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(studentUser));
        when(studentRepository.existsByUser_UserId(1L)).thenReturn(false);
        when(studentRepository.existsByRollNumberIgnoreCase("CS2026001")).thenReturn(true);

        assertThatThrownBy(() -> studentService.createProfile(1L, request))
                .isInstanceOf(DuplicateRollNumberException.class);
    }

    @Test
    void getProfile_shouldReturnProfileWhenFound() {
        Student student = Student.builder()
                .studentId(10L)
                .user(studentUser)
                .rollNumber("CS2026001")
                .branch("Computer Science")
                .cgpa(new BigDecimal("9.10"))
                .build();

        when(studentRepository.findWithUserByUserId(1L)).thenReturn(Optional.of(student));

        StudentProfileResponse response = studentService.getProfile(1L);

        assertThat(response.getStudentId()).isEqualTo(10L);
        assertThat(response.getRollNumber()).isEqualTo("CS2026001");
        assertThat(response.getCgpa()).isEqualTo(new BigDecimal("9.10"));
    }

    @Test
    void getProfile_shouldThrowNotFoundWhenMissing() {
        when(studentRepository.findWithUserByUserId(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.getProfile(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateProfile_shouldUpdateFieldsAndDetectRollNumberConflict() {
        Student existingStudent = Student.builder()
                .studentId(10L)
                .user(studentUser)
                .rollNumber("CS2026001")
                .branch("Computer Science")
                .build();

        StudentProfileUpdateRequest request = StudentProfileUpdateRequest.builder()
                .rollNumber("CS2026999")
                .branch("Information Technology")
                .build();

        when(studentRepository.findWithUserByUserId(1L)).thenReturn(Optional.of(existingStudent));
        when(studentRepository.existsByRollNumberIgnoreCaseAndStudentIdNot("CS2026999", 10L)).thenReturn(true);

        assertThatThrownBy(() -> studentService.updateProfile(1L, request))
                .isInstanceOf(DuplicateRollNumberException.class);
    }

    @Test
    void getProfileCompletion_shouldCalculate100PercentWhenAllFieldsPresent() {
        Student fullStudent = Student.builder()
                .studentId(10L)
                .user(studentUser)
                .rollNumber("CS2026001")
                .phoneNumber("+1234567890")
                .branch("Computer Science")
                .graduationYear(2026)
                .cgpa(new BigDecimal("8.50"))
                .activeBacklogs(0)
                .dateOfBirth(LocalDate.of(2003, 1, 15))
                .build();

        when(studentRepository.findByUser_UserId(1L)).thenReturn(Optional.of(fullStudent));

        ProfileCompletionResponse response = studentService.getProfileCompletion(1L);

        assertThat(response.getCompletionPercentage()).isEqualTo(100);
        assertThat(response.getTotalFields()).isEqualTo(7);
        assertThat(response.getCompletedFields()).isEqualTo(7);
        assertThat(response.getMissingFields()).isEmpty();
    }

    @Test
    void getProfileCompletion_shouldCalculatePartialPercentageWhenFieldsMissing() {
        Student partialStudent = Student.builder()
                .studentId(10L)
                .user(studentUser)
                .rollNumber("CS2026001")
                .branch("Computer Science")
                .build();

        when(studentRepository.findByUser_UserId(1L)).thenReturn(Optional.of(partialStudent));

        ProfileCompletionResponse response = studentService.getProfileCompletion(1L);

        // 2 completed fields out of 7 => round((2/7)*100) = 29%
        assertThat(response.getCompletionPercentage()).isEqualTo(29);
        assertThat(response.getCompletedFields()).isEqualTo(2);
        assertThat(response.getMissingFields()).containsExactlyInAnyOrder(
                "phoneNumber", "graduationYear", "cgpa", "activeBacklogs", "dateOfBirth"
        );
    }
}
