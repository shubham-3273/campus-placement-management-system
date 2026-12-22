package com.placement.campus_placement_system.application.controller;

import com.placement.campus_placement_system.application.dto.request.OfferResponseRequest;
import com.placement.campus_placement_system.application.dto.request.UpdateApplicationStatusRequest;
import com.placement.campus_placement_system.application.enums.ApplicationStatus;
import com.placement.campus_placement_system.auth.entity.User;
import com.placement.campus_placement_system.auth.enums.Role;
import com.placement.campus_placement_system.auth.repository.UserRepository;
import com.placement.campus_placement_system.auth.security.JwtService;
import com.placement.campus_placement_system.company.entity.Company;
import com.placement.campus_placement_system.company.entity.RecruiterCompany;
import com.placement.campus_placement_system.company.enums.CompanyStatus;
import com.placement.campus_placement_system.company.repository.CompanyRepository;
import com.placement.campus_placement_system.company.repository.RecruiterCompanyRepository;
import com.placement.campus_placement_system.job.entity.Job;
import com.placement.campus_placement_system.job.enums.JobStatus;
import com.placement.campus_placement_system.job.enums.JobType;
import com.placement.campus_placement_system.job.repository.JobRepository;
import com.placement.campus_placement_system.student.entity.Student;
import com.placement.campus_placement_system.student.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ApplicationControllerIntegrationTest {

    @Autowired private WebApplicationContext ctx;
    @Autowired private ObjectMapper mapper;
    @Autowired private UserRepository userRepo;
    @Autowired private StudentRepository studentRepo;
    @Autowired private CompanyRepository companyRepo;
    @Autowired private RecruiterCompanyRepository rcRepo;
    @Autowired private JobRepository jobRepo;
    @Autowired private PasswordEncoder encoder;
    @Autowired private JwtService jwt;

    private MockMvc mvc;
    private String tpoToken, recToken, stu1Token, stu2Token;
    private Long jobId;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(ctx).apply(SecurityMockMvcConfigurers.springSecurity()).build();
        User tpo = saveUser("TPO", "tpo.app@example.com", Role.TPO);
        User rec = saveUser("Rec", "rec.app@example.com", Role.RECRUITER);
        User stu1 = saveUser("Stu1", "stu1.app@example.com", Role.STUDENT);
        User stu2 = saveUser("Stu2", "stu2.app@example.com", Role.STUDENT);

        studentRepo.save(Student.builder().user(stu1).rollNumber("APP-01").phoneNumber("9999990001")
                .branch("Computer Science").graduationYear(2026).cgpa(new BigDecimal("8.90"))
                .activeBacklogs(0).dateOfBirth(LocalDate.of(2004, 1, 1)).build());
        studentRepo.save(Student.builder().user(stu2).rollNumber("APP-02").phoneNumber("9999990002")
                .branch("Computer Science").graduationYear(2026).cgpa(new BigDecimal("8.50"))
                .activeBacklogs(0).dateOfBirth(LocalDate.of(2004, 2, 2)).build());

        Company c = companyRepo.save(Company.builder().companyName("App Corp").industry("Tech")
                .companyEmail("hr@appcorp.example").status(CompanyStatus.APPROVED).build());
        rcRepo.save(RecruiterCompany.builder().user(rec).company(c).build());

        Job job = jobRepo.save(Job.builder().company(c).jobTitle("SWE").jobDescription("Build web platforms")
                .jobType(JobType.FULL_TIME).jobLocation("Pune").salaryPackage(new BigDecimal("1400000.00"))
                .minimumCgpa(new BigDecimal("7.00")).maximumBacklogs(0).eligibleBranches("Computer Science")
                .graduationYear(2026).applicationDeadline(LocalDateTime.now().plusDays(10))
                .jobStatus(JobStatus.APPROVED).build());
        jobId = job.getJobId();

        tpoToken = jwt.generateToken(tpo);
        recToken = jwt.generateToken(rec);
        stu1Token = jwt.generateToken(stu1);
        stu2Token = jwt.generateToken(stu2);
    }

    @Test
    void fullApplicationFlow_withResumeUploadDuplicateCheckStatusTransitionsAndOfferAcceptance() throws Exception {
        byte[] fakePdf = "%PDF-1.4\n1 0 obj\n<<>>\nendobj\n%%EOF".getBytes(StandardCharsets.UTF_8);
        MockMultipartFile resume = new MockMultipartFile("resume", "my_cv.pdf", "application/pdf", fakePdf);

        String created = mvc.perform(multipart("/api/student/jobs/{id}/apply", jobId)
                        .file(resume)
                        .header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.applicationStatus").value("APPLIED"))
                .andExpect(jsonPath("$.hasResume").value(true))
                .andReturn().getResponse().getContentAsString();
        Long appId = mapper.readTree(created).get("applicationId").asLong();

        // Duplicate apply rejected
        mvc.perform(post("/api/student/jobs/{id}/apply", jobId)
                        .header("Authorization", "Bearer " + stu1Token)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isConflict());

        // Student 2 cannot download Student 1's resume
        mvc.perform(get("/api/applications/{id}/resume", appId)
                        .header("Authorization", "Bearer " + stu2Token))
                .andExpect(status().isForbidden());

        // Recruiter & TPO can download resume
        mvc.perform(get("/api/applications/{id}/resume", appId)
                        .header("Authorization", "Bearer " + recToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));

        mvc.perform(get("/api/applications/{id}/resume", appId)
                        .header("Authorization", "Bearer " + tpoToken))
                .andExpect(status().isOk());

        // Invalid transition APPLIED -> ACCEPTED rejected
        mvc.perform(patch("/api/recruiter/applications/{id}/status", appId)
                        .header("Authorization", "Bearer " + recToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(new UpdateApplicationStatusRequest(ApplicationStatus.ACCEPTED, "skip"))))
                .andExpect(status().isBadRequest());

        // Valid transitions APPLIED -> SHORTLISTED -> OFFERED
        mvc.perform(patch("/api/recruiter/applications/{id}/status", appId)
                        .header("Authorization", "Bearer " + recToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(new UpdateApplicationStatusRequest(ApplicationStatus.SHORTLISTED, "Strong resume"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applicationStatus").value("SHORTLISTED"));

        mvc.perform(patch("/api/recruiter/applications/{id}/status", appId)
                        .header("Authorization", "Bearer " + recToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(new UpdateApplicationStatusRequest(ApplicationStatus.OFFERED, "Welcome aboard!"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applicationStatus").value("OFFERED"));

        // Student accepts offer
        mvc.perform(patch("/api/student/applications/{id}/offer-response", appId)
                        .header("Authorization", "Bearer " + stu1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(new OfferResponseRequest(true))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applicationStatus").value("ACCEPTED"));
    }

    @Test
    void resumeUpload_shouldRejectNonPdfFile() throws Exception {
        MockMultipartFile exe = new MockMultipartFile("resume", "malware.exe", "application/octet-stream",
                "MZnotapdf".getBytes(StandardCharsets.UTF_8));
        mvc.perform(multipart("/api/student/jobs/{id}/apply", jobId)
                        .file(exe)
                        .header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isBadRequest());
    }

    private User saveUser(String name, String email, Role role) {
        return userRepo.save(User.builder().name(name).email(email)
                .password(encoder.encode("Pass@1234")).role(role).active(true).build());
    }
}
