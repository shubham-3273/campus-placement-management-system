package com.placement.campus_placement_system.recruitment.controller;

import com.placement.campus_placement_system.application.entity.Application;
import com.placement.campus_placement_system.application.enums.ApplicationStatus;
import com.placement.campus_placement_system.application.repository.ApplicationRepository;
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
import com.placement.campus_placement_system.recruitment.dto.request.RecruitmentRoundRequest;
import com.placement.campus_placement_system.recruitment.dto.request.RoundResultRequest;
import com.placement.campus_placement_system.recruitment.enums.RoundResult;
import com.placement.campus_placement_system.recruitment.enums.RoundType;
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
import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class RecruitmentControllerIntegrationTest {

    @Autowired private WebApplicationContext ctx;
    @Autowired private ObjectMapper mapper;
    @Autowired private UserRepository userRepo;
    @Autowired private StudentRepository studentRepo;
    @Autowired private CompanyRepository companyRepo;
    @Autowired private RecruiterCompanyRepository rcRepo;
    @Autowired private JobRepository jobRepo;
    @Autowired private ApplicationRepository appRepo;
    @Autowired private PasswordEncoder encoder;
    @Autowired private JwtService jwt;

    private MockMvc mvc;
    private String tpoToken, recToken, stuToken;
    private Long jobId, appId;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(ctx).apply(SecurityMockMvcConfigurers.springSecurity()).build();
        User tpo = saveUser("TPO", "tpo.rec@example.com", Role.TPO);
        User rec = saveUser("Rec", "rec.rec@example.com", Role.RECRUITER);
        User stu = saveUser("Stu", "stu.rec@example.com", Role.STUDENT);
        Student s = studentRepo.save(Student.builder().user(stu).rollNumber("REC-01").phoneNumber("9999900011")
                .branch("Computer Science").graduationYear(2026).cgpa(new BigDecimal("9.00"))
                .activeBacklogs(0).dateOfBirth(LocalDate.of(2004, 1, 1)).build());
        Company c = companyRepo.save(Company.builder().companyName("Rec Corp").industry("IT")
                .companyEmail("hr@reccorp.example").status(CompanyStatus.APPROVED).build());
        rcRepo.save(RecruiterCompany.builder().user(rec).company(c).build());
        Job j = jobRepo.save(Job.builder().company(c).jobTitle("SDE").jobDescription("Software engineer")
                .jobType(JobType.FULL_TIME).jobLocation("Noida").salaryPackage(new BigDecimal("1200000.00"))
                .minimumCgpa(new BigDecimal("7.00")).maximumBacklogs(0).eligibleBranches("ALL")
                .graduationYear(2026).applicationDeadline(LocalDateTime.now().plusDays(7))
                .jobStatus(JobStatus.APPROVED).build());
        Application a = appRepo.save(Application.builder().student(s).job(j)
                .applicationStatus(ApplicationStatus.APPLIED).build());
        jobId = j.getJobId();
        appId = a.getApplicationId();
        tpoToken = jwt.generateToken(tpo);
        recToken = jwt.generateToken(rec);
        stuToken = jwt.generateToken(stu);
    }

    @Test
    void recruitmentLifecycle_scheduleRecordResultStudentViewAndTpoOverview() throws Exception {
        RecruitmentRoundRequest roundReq = RecruitmentRoundRequest.builder()
                .roundName("Technical Interview 1")
                .roundType(RoundType.TECHNICAL_INTERVIEW)
                .description("DSA and System Design basics")
                .scheduledAt(LocalDateTime.now().plusDays(3))
                .meetingLink("https://meet.example.com/round-1")
                .roundOrder(1)
                .build();

        String created = mvc.perform(post("/api/recruiter/jobs/{jobId}/rounds", jobId)
                        .header("Authorization", "Bearer " + recToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(roundReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roundName").value("Technical Interview 1"))
                .andReturn().getResponse().getContentAsString();
        Long roundId = mapper.readTree(created).get("roundId").asLong();

        RoundResultRequest resReq = RoundResultRequest.builder()
                .applicationId(appId)
                .result(RoundResult.PASSED)
                .marks(new BigDecimal("88.50"))
                .feedback("Strong problem-solving skills")
                .build();

        mvc.perform(post("/api/recruiter/rounds/{roundId}/results", roundId)
                        .header("Authorization", "Bearer " + recToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(resReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("PASSED"));

        mvc.perform(get("/api/student/applications/{appId}/rounds", appId)
                        .header("Authorization", "Bearer " + stuToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].result").value("PASSED"));

        mvc.perform(get("/api/student/rounds/schedule")
                        .header("Authorization", "Bearer " + stuToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].roundName").value("Technical Interview 1"));

        mvc.perform(get("/api/tpo/recruitment/overview")
                        .header("Authorization", "Bearer " + tpoToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRounds").isNumber())
                .andExpect(jsonPath("$.passedCount").isNumber());
    }

    private User saveUser(String name, String email, Role role) {
        return userRepo.save(User.builder().name(name).email(email)
                .password(encoder.encode("Pass@1234")).role(role).active(true).build());
    }
}
