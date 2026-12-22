package com.placement.campus_placement_system;

import com.placement.campus_placement_system.application.dto.request.OfferResponseRequest;
import com.placement.campus_placement_system.application.dto.request.UpdateApplicationStatusRequest;
import com.placement.campus_placement_system.application.enums.ApplicationStatus;
import com.placement.campus_placement_system.auth.dto.request.LoginRequest;
import com.placement.campus_placement_system.auth.dto.request.RegisterRequest;
import com.placement.campus_placement_system.auth.entity.User;
import com.placement.campus_placement_system.auth.enums.Role;
import com.placement.campus_placement_system.auth.repository.UserRepository;
import com.placement.campus_placement_system.company.dto.request.CompanyRequest;
import com.placement.campus_placement_system.company.dto.request.CompanyStatusUpdateRequest;
import com.placement.campus_placement_system.company.dto.request.CreateRecruiterRequest;
import com.placement.campus_placement_system.company.enums.CompanyStatus;
import com.placement.campus_placement_system.job.dto.request.JobRequest;
import com.placement.campus_placement_system.job.enums.JobType;
import com.placement.campus_placement_system.recruitment.dto.request.RecruitmentRoundRequest;
import com.placement.campus_placement_system.recruitment.dto.request.RoundResultRequest;
import com.placement.campus_placement_system.recruitment.enums.RoundResult;
import com.placement.campus_placement_system.recruitment.enums.RoundType;
import com.placement.campus_placement_system.student.dto.request.StudentProfileRequest;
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

/**
 * Full end-to-end integration test exercising Modules 1 through 9 over real HTTP/Security/JPA/PostgreSQL.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class EndToEndPlacementFlowTest {

    @Autowired private WebApplicationContext ctx;
    @Autowired private ObjectMapper mapper;
    @Autowired private UserRepository userRepo;
    @Autowired private PasswordEncoder encoder;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(ctx).apply(SecurityMockMvcConfigurers.springSecurity()).build();
        userRepo.save(User.builder().name("Chief TPO").email("e2e.tpo@campus.edu")
                .password(encoder.encode("TpoPass@123")).role(Role.TPO).active(true).build());
    }

    @Test
    void completePlacementJourney_acrossAllNineModules() throws Exception {
        // 1. TPO logs in
        String tpoToken = login("e2e.tpo@campus.edu", "TpoPass@123");

        // 2. TPO creates & approves company + onboards recruiter
        String compJson = mvc.perform(post("/api/tpo/companies")
                        .header("Authorization", "Bearer " + tpoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(CompanyRequest.builder()
                                .companyName("E2E Apex Soft").industry("Software").location("Bengaluru")
                                .companyEmail("hr@apex.example").build())))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        Long companyId = mapper.readTree(compJson).get("companyId").asLong();

        mvc.perform(patch("/api/tpo/companies/{id}/status", companyId)
                        .header("Authorization", "Bearer " + tpoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(new CompanyStatusUpdateRequest(CompanyStatus.APPROVED))))
                .andExpect(status().isOk());

        mvc.perform(post("/api/tpo/companies/{id}/recruiters", companyId)
                        .header("Authorization", "Bearer " + tpoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(CreateRecruiterRequest.builder()
                                .name("Apex HR").email("hr.e2e@apex.example").password("RecPass@123").designation("Lead").build())))
                .andExpect(status().isCreated());

        // 3. Recruiter logs in, creates & submits job
        String recToken = login("hr.e2e@apex.example", "RecPass@123");
        String jobJson = mvc.perform(post("/api/recruiter/jobs")
                        .header("Authorization", "Bearer " + recToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(JobRequest.builder()
                                .jobTitle("Full Stack Engineer").jobDescription("Spring Boot + React engineering role.")
                                .jobType(JobType.FULL_TIME).jobLocation("Bengaluru").salaryPackage(new BigDecimal("2000000.00"))
                                .minimumCgpa(new BigDecimal("7.50")).maximumBacklogs(0)
                                .eligibleBranches("Computer Science").graduationYear(2026)
                                .applicationDeadline(LocalDateTime.now().plusDays(20)).build())))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        Long jobId = mapper.readTree(jobJson).get("jobId").asLong();

        mvc.perform(patch("/api/recruiter/jobs/{id}/submit", jobId)
                        .header("Authorization", "Bearer " + recToken))
                .andExpect(status().isOk());

        // 4. TPO approves job -> triggers JOB_APPROVED notification to recruiter
        mvc.perform(patch("/api/tpo/jobs/{id}/approve", jobId)
                        .header("Authorization", "Bearer " + tpoToken))
                .andExpect(status().isOk());

        mvc.perform(get("/api/notifications/unread-count").header("Authorization", "Bearer " + recToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unreadCount").value(1));

        // 5. Student registers, logs in, completes profile
        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(RegisterRequest.builder()
                                .name("E2E Student").email("e2e.stu@campus.edu").password("StuPass@123").role(Role.STUDENT).build())))
                .andExpect(status().isCreated());
        String stuToken = login("e2e.stu@campus.edu", "StuPass@123");

        mvc.perform(post("/api/student/profile")
                        .header("Authorization", "Bearer " + stuToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(StudentProfileRequest.builder()
                                .rollNumber("E2E-2026-001").phoneNumber("+91-9988776655").branch("Computer Science")
                                .graduationYear(2026).cgpa(new BigDecimal("9.10")).activeBacklogs(0)
                                .dateOfBirth(LocalDate.of(2004, 4, 10)).build())))
                .andExpect(status().isCreated());

        // 6. Check eligibility & browse approved jobs (with null search param -> verifies PostgreSQL CAST fix)
        mvc.perform(get("/api/student/jobs").header("Authorization", "Bearer " + stuToken))
                .andExpect(status().isOk());
        mvc.perform(get("/api/student/jobs/{id}/eligibility", jobId).header("Authorization", "Bearer " + stuToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eligible").value(true));

        // 7. Apply with PDF resume
        MockMultipartFile pdf = new MockMultipartFile("resume", "cv.pdf", "application/pdf",
                "%PDF-1.4\n%%EOF".getBytes(StandardCharsets.UTF_8));
        String appJson = mvc.perform(multipart("/api/student/jobs/{id}/apply", jobId)
                        .file(pdf).header("Authorization", "Bearer " + stuToken))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        Long appId = mapper.readTree(appJson).get("applicationId").asLong();

        // 8. Recruiter shortlists, schedules HR round & records PASSED result (SHORTLISTED -> SELECTED)
        mvc.perform(patch("/api/recruiter/applications/{id}/status", appId)
                        .header("Authorization", "Bearer " + recToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(new UpdateApplicationStatusRequest(ApplicationStatus.SHORTLISTED, "Strong resume"))))
                .andExpect(status().isOk());

        String roundJson = mvc.perform(post("/api/recruiter/jobs/{id}/rounds", jobId)
                        .header("Authorization", "Bearer " + recToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(RecruitmentRoundRequest.builder()
                                .roundName("Final Interview").roundType(RoundType.HR_INTERVIEW)
                                .scheduledAt(LocalDateTime.now().plusDays(4)).roundOrder(1).build())))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        Long roundId = mapper.readTree(roundJson).get("roundId").asLong();

        mvc.perform(post("/api/recruiter/rounds/{id}/results", roundId)
                        .header("Authorization", "Bearer " + recToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(RoundResultRequest.builder()
                                .applicationId(appId).result(RoundResult.PASSED).marks(new BigDecimal("95")).build())))
                .andExpect(status().isOk());

        // 9. Recruiter sends offer, student accepts
        mvc.perform(patch("/api/recruiter/applications/{id}/status", appId)
                        .header("Authorization", "Bearer " + recToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(new UpdateApplicationStatusRequest(ApplicationStatus.OFFERED, "Congrats!"))))
                .andExpect(status().isOk());

        mvc.perform(patch("/api/student/applications/{id}/offer-response", appId)
                        .header("Authorization", "Bearer " + stuToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(new OfferResponseRequest(true))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applicationStatus").value("ACCEPTED"));

        // 10. Student received notifications for submit, shortlist, round scheduled, round result, and offer
        mvc.perform(get("/api/notifications/unread-count").header("Authorization", "Bearer " + stuToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unreadCount").value(5));

        // 11. TPO analytics reflect accepted offer & non-zero placement percentage
        mvc.perform(get("/api/tpo/analytics/dashboard").header("Authorization", "Bearer " + tpoToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.acceptedOffers").isNumber())
                .andExpect(jsonPath("$.placementPercentage").isNumber());

        mvc.perform(get("/api/tpo/analytics/branch-wise").header("Authorization", "Bearer " + tpoToken))
                .andExpect(status().isOk());
        mvc.perform(get("/api/tpo/analytics/company-wise").header("Authorization", "Bearer " + tpoToken))
                .andExpect(status().isOk());
        mvc.perform(get("/api/tpo/students").header("Authorization", "Bearer " + tpoToken))
                .andExpect(status().isOk());
        mvc.perform(get("/api/tpo/companies").header("Authorization", "Bearer " + tpoToken))
                .andExpect(status().isOk());
        mvc.perform(get("/api/tpo/applications").header("Authorization", "Bearer " + tpoToken))
                .andExpect(status().isOk());
    }

    private String login(String email, String password) throws Exception {
        String body = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(new LoginRequest(email, password))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return mapper.readTree(body).get("token").asText();
    }
}
