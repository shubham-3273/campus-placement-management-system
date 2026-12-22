package com.placement.campus_placement_system.student.controller;

import com.placement.campus_placement_system.auth.entity.User;
import com.placement.campus_placement_system.auth.enums.Role;
import com.placement.campus_placement_system.auth.repository.UserRepository;
import com.placement.campus_placement_system.auth.security.JwtService;
import com.placement.campus_placement_system.student.dto.request.StudentProfileRequest;
import com.placement.campus_placement_system.student.dto.request.StudentProfileUpdateRequest;
import com.placement.campus_placement_system.student.entity.Student;
import com.placement.campus_placement_system.student.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class StudentControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    private MockMvc mockMvc;

    private User studentA;
    private User studentB;
    private User tpoUser;
    private User recruiterUser;

    private String tokenStudentA;
    private String tokenStudentB;
    private String tokenTpo;
    private String tokenRecruiter;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();

        studentA = createUser("Student Alpha", "alpha@example.com", Role.STUDENT);
        studentB = createUser("Student Beta", "beta@example.com", Role.STUDENT);
        tpoUser = createUser("TPO Officer", "tpo.officer@example.com", Role.TPO);
        recruiterUser = createUser("Company Recruiter", "recruiter.staff@example.com", Role.RECRUITER);

        tokenStudentA = jwtService.generateToken(studentA);
        tokenStudentB = jwtService.generateToken(studentB);
        tokenTpo = jwtService.generateToken(tpoUser);
        tokenRecruiter = jwtService.generateToken(recruiterUser);
    }

    @Test
    void createProfile_shouldSucceedForAuthenticatedStudent() throws Exception {
        StudentProfileRequest request = StudentProfileRequest.builder()
                .rollNumber("CS2026-001")
                .phoneNumber("+1-555-123-4567")
                .branch("Computer Science")
                .graduationYear(2026)
                .cgpa(new BigDecimal("9.25"))
                .activeBacklogs(0)
                .dateOfBirth(LocalDate.of(2003, 7, 21))
                .build();

        mockMvc.perform(post("/api/student/profile")
                        .header("Authorization", "Bearer " + tokenStudentA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentId").isNumber())
                .andExpect(jsonPath("$.userId").value(studentA.getUserId()))
                .andExpect(jsonPath("$.name").value("Student Alpha"))
                .andExpect(jsonPath("$.email").value("alpha@example.com"))
                .andExpect(jsonPath("$.rollNumber").value("CS2026-001"))
                .andExpect(jsonPath("$.branch").value("Computer Science"))
                .andExpect(jsonPath("$.cgpa").value(9.25));

        assertThat(studentRepository.existsByUser_UserId(studentA.getUserId())).isTrue();
    }

    @Test
    void createProfile_shouldRejectDuplicateProfileForSameStudent() throws Exception {
        createStudentProfile(studentA, "CS2026-001");

        StudentProfileRequest request = StudentProfileRequest.builder()
                .rollNumber("CS2026-999")
                .branch("Information Technology")
                .build();

        mockMvc.perform(post("/api/student/profile")
                        .header("Authorization", "Bearer " + tokenStudentA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("A student profile already exists for this account"));
    }

    @Test
    void createProfile_shouldRejectDuplicateRollNumberAcrossStudents() throws Exception {
        createStudentProfile(studentA, "CS2026-SHARED");

        StudentProfileRequest request = StudentProfileRequest.builder()
                .rollNumber("CS2026-SHARED")
                .branch("Mechanical Engineering")
                .build();

        mockMvc.perform(post("/api/student/profile")
                        .header("Authorization", "Bearer " + tokenStudentB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("A student with this roll number already exists"));
    }

    @Test
    void createProfile_shouldRejectInvalidCgpa() throws Exception {
        StudentProfileRequest request = StudentProfileRequest.builder()
                .rollNumber("CS2026-002")
                .branch("Computer Science")
                .cgpa(new BigDecimal("11.50"))
                .build();

        mockMvc.perform(post("/api/student/profile")
                        .header("Authorization", "Bearer " + tokenStudentA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.cgpa").exists());
    }

    @Test
    void createProfile_shouldRejectNegativeBacklogs() throws Exception {
        StudentProfileRequest request = StudentProfileRequest.builder()
                .rollNumber("CS2026-003")
                .branch("Computer Science")
                .activeBacklogs(-1)
                .build();

        mockMvc.perform(post("/api/student/profile")
                        .header("Authorization", "Bearer " + tokenStudentA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.activeBacklogs").exists());
    }

    @Test
    void createProfile_shouldRejectMissingRequiredFields() throws Exception {
        StudentProfileRequest request = StudentProfileRequest.builder()
                .rollNumber("")
                .branch("")
                .build();

        mockMvc.perform(post("/api/student/profile")
                        .header("Authorization", "Bearer " + tokenStudentA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.rollNumber").exists())
                .andExpect(jsonPath("$.validationErrors.branch").exists());
    }

    @Test
    void getProfile_shouldReturnOwnProfile() throws Exception {
        createStudentProfile(studentA, "CS2026-010");

        mockMvc.perform(get("/api/student/profile")
                        .header("Authorization", "Bearer " + tokenStudentA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(studentA.getUserId()))
                .andExpect(jsonPath("$.name").value("Student Alpha"))
                .andExpect(jsonPath("$.email").value("alpha@example.com"))
                .andExpect(jsonPath("$.rollNumber").value("CS2026-010"));
    }

    @Test
    void getProfile_shouldReturn404WhenProfileDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/student/profile")
                        .header("Authorization", "Bearer " + tokenStudentA))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void updateProfile_shouldModifyAllowedFields() throws Exception {
        createStudentProfile(studentA, "CS2026-INITIAL");

        StudentProfileUpdateRequest updateRequest = StudentProfileUpdateRequest.builder()
                .rollNumber("CS2026-UPDATED")
                .phoneNumber("+1-987-654-3210")
                .branch("Data Science")
                .graduationYear(2027)
                .cgpa(new BigDecimal("9.50"))
                .activeBacklogs(1)
                .dateOfBirth(LocalDate.of(2003, 8, 12))
                .build();

        mockMvc.perform(put("/api/student/profile")
                        .header("Authorization", "Bearer " + tokenStudentA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rollNumber").value("CS2026-UPDATED"))
                .andExpect(jsonPath("$.branch").value("Data Science"))
                .andExpect(jsonPath("$.graduationYear").value(2027))
                .andExpect(jsonPath("$.cgpa").value(9.50))
                .andExpect(jsonPath("$.activeBacklogs").value(1));
    }

    @Test
    void student_shouldAccessOnlyTheirOwnProfile() throws Exception {
        createStudentProfile(studentA, "CS2026-ALPHA");
        createStudentProfile(studentB, "CS2026-BETA");

        mockMvc.perform(get("/api/student/profile")
                        .header("Authorization", "Bearer " + tokenStudentA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rollNumber").value("CS2026-ALPHA"))
                .andExpect(jsonPath("$.userId").value(studentA.getUserId()));

        mockMvc.perform(get("/api/student/profile")
                        .header("Authorization", "Bearer " + tokenStudentB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rollNumber").value("CS2026-BETA"))
                .andExpect(jsonPath("$.userId").value(studentB.getUserId()));
    }

    @Test
    void endpoints_shouldRejectUnauthenticatedAccess() throws Exception {
        mockMvc.perform(get("/api/student/profile")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/student/profile")).andExpect(status().isUnauthorized());
        mockMvc.perform(put("/api/student/profile")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/student/profile/completion")).andExpect(status().isUnauthorized());
    }

    @Test
    void endpoints_shouldRejectTpoAndRecruiterRoles() throws Exception {
        mockMvc.perform(get("/api/student/profile")
                        .header("Authorization", "Bearer " + tokenTpo))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(get("/api/student/profile")
                        .header("Authorization", "Bearer " + tokenRecruiter))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void getProfileCompletion_shouldCalculatePercentageAndMissingFieldsAccurately() throws Exception {
        // Create partial profile: only rollNumber and branch provided
        studentRepository.save(Student.builder()
                .user(studentA)
                .rollNumber("CS2026-PARTIAL")
                .branch("Computer Science")
                .build());

        // 2 of 7 fields filled => round((2/7)*100) = 29%
        mockMvc.perform(get("/api/student/profile/completion")
                        .header("Authorization", "Bearer " + tokenStudentA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completionPercentage").value(29))
                .andExpect(jsonPath("$.totalFields").value(7))
                .andExpect(jsonPath("$.completedFields").value(2))
                .andExpect(jsonPath("$.missingFields.length()").value(5));

        // Now complete all remaining fields
        StudentProfileUpdateRequest completeRequest = StudentProfileUpdateRequest.builder()
                .rollNumber("CS2026-COMPLETE")
                .phoneNumber("+1-555-000-1111")
                .branch("Computer Science")
                .graduationYear(2026)
                .cgpa(new BigDecimal("9.00"))
                .activeBacklogs(0)
                .dateOfBirth(LocalDate.of(2003, 10, 10))
                .build();

        mockMvc.perform(put("/api/student/profile")
                        .header("Authorization", "Bearer " + tokenStudentA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(completeRequest)))
                .andExpect(status().isOk());

        // 7 of 7 fields filled => 100%
        mockMvc.perform(get("/api/student/profile/completion")
                        .header("Authorization", "Bearer " + tokenStudentA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completionPercentage").value(100))
                .andExpect(jsonPath("$.completedFields").value(7))
                .andExpect(jsonPath("$.missingFields.length()").value(0));
    }

    private User createUser(String name, String email, Role role) {
        return userRepository.save(User.builder()
                .name(name)
                .email(email)
                .password(passwordEncoder.encode("SecretPass@123"))
                .role(role)
                .active(true)
                .build());
    }

    private Student createStudentProfile(User user, String rollNumber) {
        return studentRepository.save(Student.builder()
                .user(user)
                .rollNumber(rollNumber)
                .phoneNumber("+1234567890")
                .branch("Computer Science")
                .graduationYear(2026)
                .cgpa(new BigDecimal("8.50"))
                .activeBacklogs(0)
                .dateOfBirth(LocalDate.of(2003, 1, 1))
                .build());
    }
}
