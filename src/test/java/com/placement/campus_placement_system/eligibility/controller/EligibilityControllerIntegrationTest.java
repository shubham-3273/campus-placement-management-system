package com.placement.campus_placement_system.eligibility.controller;

import com.placement.campus_placement_system.auth.entity.User;
import com.placement.campus_placement_system.auth.enums.Role;
import com.placement.campus_placement_system.auth.repository.UserRepository;
import com.placement.campus_placement_system.auth.security.JwtService;
import com.placement.campus_placement_system.company.entity.Company;
import com.placement.campus_placement_system.company.enums.CompanyStatus;
import com.placement.campus_placement_system.company.repository.CompanyRepository;
import com.placement.campus_placement_system.eligibility.dto.request.EligibilityCriteriaRequest;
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
class EligibilityControllerIntegrationTest {

    @Autowired private WebApplicationContext ctx;
    @Autowired private ObjectMapper mapper;
    @Autowired private UserRepository userRepo;
    @Autowired private StudentRepository studentRepo;
    @Autowired private CompanyRepository companyRepo;
    @Autowired private JobRepository jobRepo;
    @Autowired private PasswordEncoder encoder;
    @Autowired private JwtService jwt;

    private MockMvc mvc;
    private String tpoToken, eligibleStudentToken, ineligibleStudentToken;
    private Long jobId;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(ctx).apply(SecurityMockMvcConfigurers.springSecurity()).build();
        User tpo = saveUser("TPO", "tpo.elig@example.com", Role.TPO);
        User stu1 = saveUser("Eligible Stu", "elig.stu@example.com", Role.STUDENT);
        User stu2 = saveUser("Ineligible Stu", "inelig.stu@example.com", Role.STUDENT);

        studentRepo.save(Student.builder().user(stu1).rollNumber("ELIG-01").phoneNumber("9999999991")
                .branch("Computer Science").graduationYear(2026).cgpa(new BigDecimal("8.80"))
                .activeBacklogs(0).dateOfBirth(LocalDate.of(2004, 1, 1)).build());

        studentRepo.save(Student.builder().user(stu2).rollNumber("ELIG-02").phoneNumber("9999999992")
                .branch("Civil").graduationYear(2026).cgpa(new BigDecimal("6.20"))
                .activeBacklogs(2).dateOfBirth(LocalDate.of(2004, 2, 2)).build());

        Company c = companyRepo.save(Company.builder().companyName("Elig Corp").industry("Tech")
                .companyEmail("hr@elig.example").status(CompanyStatus.APPROVED).build());

        Job job = jobRepo.save(Job.builder().company(c).jobTitle("SDE I").jobDescription("Full stack role")
                .jobType(JobType.FULL_TIME).jobLocation("Bengaluru").salaryPackage(new BigDecimal("1500000.00"))
                .minimumCgpa(new BigDecimal("7.50")).maximumBacklogs(0).eligibleBranches("Computer Science,IT")
                .graduationYear(2026).applicationDeadline(LocalDateTime.now().plusDays(15))
                .jobStatus(JobStatus.APPROVED).build());
        jobId = job.getJobId();

        tpoToken = jwt.generateToken(tpo);
        eligibleStudentToken = jwt.generateToken(stu1);
        ineligibleStudentToken = jwt.generateToken(stu2);
    }

    @Test
    void eligibilityEngine_evaluatesEligibleAndIneligibleStudentsWithReasons() throws Exception {
        EligibilityCriteriaRequest policy = EligibilityCriteriaRequest.builder()
                .criteriaName("Placement Policy 2026")
                .minimumCgpa(new BigDecimal("6.50"))
                .maximumBacklogs(1)
                .eligibleBranches("ALL")
                .graduationYear(2026)
                .requireCompleteProfile(true)
                .minimumProfileCompletion(100)
                .active(true)
                .build();

        mvc.perform(post("/api/tpo/eligibility/criteria")
                        .header("Authorization", "Bearer " + tpoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(policy)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.criteriaName").value("Placement Policy 2026"));

        mvc.perform(get("/api/student/jobs/{id}/eligibility", jobId)
                        .header("Authorization", "Bearer " + eligibleStudentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eligible").value(true))
                .andExpect(jsonPath("$.reasons.length()").value(0));

        mvc.perform(get("/api/student/jobs/{id}/eligibility", jobId)
                        .header("Authorization", "Bearer " + ineligibleStudentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eligible").value(false))
                .andExpect(jsonPath("$.reasons").isNotEmpty());
    }

    private User saveUser(String name, String email, Role role) {
        return userRepo.save(User.builder().name(name).email(email)
                .password(encoder.encode("Pass@1234")).role(role).active(true).build());
    }
}
