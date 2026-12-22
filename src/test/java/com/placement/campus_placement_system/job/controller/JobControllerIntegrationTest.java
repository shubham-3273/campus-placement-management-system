package com.placement.campus_placement_system.job.controller;

import com.placement.campus_placement_system.auth.entity.User;
import com.placement.campus_placement_system.auth.enums.Role;
import com.placement.campus_placement_system.auth.repository.UserRepository;
import com.placement.campus_placement_system.auth.security.JwtService;
import com.placement.campus_placement_system.company.entity.Company;
import com.placement.campus_placement_system.company.entity.RecruiterCompany;
import com.placement.campus_placement_system.company.enums.CompanyStatus;
import com.placement.campus_placement_system.company.repository.CompanyRepository;
import com.placement.campus_placement_system.company.repository.RecruiterCompanyRepository;
import com.placement.campus_placement_system.job.dto.request.JobRejectRequest;
import com.placement.campus_placement_system.job.dto.request.JobRequest;
import com.placement.campus_placement_system.job.enums.JobType;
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
import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class JobControllerIntegrationTest {

    @Autowired private WebApplicationContext ctx;
    @Autowired private ObjectMapper mapper;
    @Autowired private UserRepository userRepo;
    @Autowired private CompanyRepository companyRepo;
    @Autowired private RecruiterCompanyRepository rcRepo;
    @Autowired private PasswordEncoder encoder;
    @Autowired private JwtService jwt;

    private MockMvc mvc;
    private String tpoToken, studentToken, recAToken, recBToken;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(ctx).apply(SecurityMockMvcConfigurers.springSecurity()).build();
        User tpo = saveUser("TPO", "tpo.job@example.com", Role.TPO);
        User stu = saveUser("Stu", "stu.job@example.com", Role.STUDENT);
        User recA = saveUser("RecA", "reca.job@example.com", Role.RECRUITER);
        User recB = saveUser("RecB", "recb.job@example.com", Role.RECRUITER);

        Company ca = companyRepo.save(Company.builder().companyName("Alpha Systems").industry("IT")
                .companyEmail("hr@alpha.example").status(CompanyStatus.APPROVED).build());
        Company cb = companyRepo.save(Company.builder().companyName("Beta Labs").industry("AI")
                .companyEmail("hr@beta.example").status(CompanyStatus.APPROVED).build());

        rcRepo.save(RecruiterCompany.builder().user(recA).company(ca).build());
        rcRepo.save(RecruiterCompany.builder().user(recB).company(cb).build());

        tpoToken = jwt.generateToken(tpo);
        studentToken = jwt.generateToken(stu);
        recAToken = jwt.generateToken(recA);
        recBToken = jwt.generateToken(recB);
    }

    @Test
    void fullJobLifecycle_createSubmitApproveBrowseAndClose() throws Exception {
        JobRequest req = JobRequest.builder()
                .jobTitle("Backend Engineer")
                .jobDescription("Build scalable Spring Boot services for campus hiring.")
                .jobType(JobType.FULL_TIME)
                .jobLocation("Bengaluru")
                .salaryPackage(new BigDecimal("1800000.00"))
                .minimumCgpa(new BigDecimal("7.50"))
                .maximumBacklogs(0)
                .eligibleBranches("Computer Science,Information Technology")
                .graduationYear(2026)
                .applicationDeadline(LocalDateTime.now().plusDays(14))
                .build();

        String created = mvc.perform(post("/api/recruiter/jobs")
                        .header("Authorization", "Bearer " + recAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.jobStatus").value("DRAFT"))
                .andReturn().getResponse().getContentAsString();

        Long jobId = mapper.readTree(created).get("jobId").asLong();

        // Draft not visible to students
        mvc.perform(get("/api/student/jobs/{id}", jobId).header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isNotFound());

        // Recruiter B cannot access Recruiter A's job
        mvc.perform(get("/api/recruiter/jobs/{id}", jobId).header("Authorization", "Bearer " + recBToken))
                .andExpect(status().isForbidden());

        // Submit for TPO approval
        mvc.perform(patch("/api/recruiter/jobs/{id}/submit", jobId).header("Authorization", "Bearer " + recAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jobStatus").value("PENDING_APPROVAL"));

        // TPO approves
        mvc.perform(patch("/api/tpo/jobs/{id}/approve", jobId).header("Authorization", "Bearer " + tpoToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jobStatus").value("APPROVED"));

        // Now visible to students
        mvc.perform(get("/api/student/jobs/{id}", jobId).header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jobTitle").value("Backend Engineer"));

        // TPO closes job
        mvc.perform(patch("/api/tpo/jobs/{id}/close", jobId).header("Authorization", "Bearer " + tpoToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jobStatus").value("CLOSED"));
    }

    @Test
    void tpo_canRejectPendingJobWithReason() throws Exception {
        JobRequest req = JobRequest.builder()
                .jobTitle("QA Intern")
                .jobDescription("Testing automation pipelines and API regression suites.")
                .jobType(JobType.INTERNSHIP)
                .jobLocation("Remote")
                .salaryPackage(new BigDecimal("40000.00"))
                .minimumCgpa(new BigDecimal("6.00"))
                .maximumBacklogs(1)
                .eligibleBranches("ALL")
                .graduationYear(2026)
                .applicationDeadline(LocalDateTime.now().plusDays(10))
                .build();

        String created = mvc.perform(post("/api/recruiter/jobs")
                        .header("Authorization", "Bearer " + recAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long jobId = mapper.readTree(created).get("jobId").asLong();

        mvc.perform(patch("/api/recruiter/jobs/{id}/submit", jobId).header("Authorization", "Bearer " + recAToken))
                .andExpect(status().isOk());

        mvc.perform(patch("/api/tpo/jobs/{id}/reject", jobId)
                        .header("Authorization", "Bearer " + tpoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(new JobRejectRequest("Missing stipend period details"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jobStatus").value("REJECTED"))
                .andExpect(jsonPath("$.rejectionReason").value("Missing stipend period details"));
    }

    private User saveUser(String name, String email, Role role) {
        return userRepo.save(User.builder().name(name).email(email)
                .password(encoder.encode("Pass@1234")).role(role).active(true).build());
    }
}
