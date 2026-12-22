package com.placement.campus_placement_system.company.controller;

import com.placement.campus_placement_system.auth.entity.User;
import com.placement.campus_placement_system.auth.enums.Role;
import com.placement.campus_placement_system.auth.repository.UserRepository;
import com.placement.campus_placement_system.auth.security.JwtService;
import com.placement.campus_placement_system.company.dto.request.CompanyRequest;
import com.placement.campus_placement_system.company.dto.request.CompanyStatusUpdateRequest;
import com.placement.campus_placement_system.company.dto.request.CreateRecruiterRequest;
import com.placement.campus_placement_system.company.entity.Company;
import com.placement.campus_placement_system.company.entity.RecruiterCompany;
import com.placement.campus_placement_system.company.enums.CompanyStatus;
import com.placement.campus_placement_system.company.repository.CompanyRepository;
import com.placement.campus_placement_system.company.repository.RecruiterCompanyRepository;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CompanyControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private RecruiterCompanyRepository recruiterCompanyRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    private MockMvc mockMvc;
    private String tpoToken;
    private String studentToken;
    private String recruiterAToken;
    private String recruiterBToken;
    private Company companyA;
    private Company companyB;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();

        User tpo = createUser("TPO Admin", "tpo.comp@example.com", Role.TPO);
        User student = createUser("Student User", "student.comp@example.com", Role.STUDENT);
        User recruiterA = createUser("Recruiter A", "recruiter.a@example.com", Role.RECRUITER);
        User recruiterB = createUser("Recruiter B", "recruiter.b@example.com", Role.RECRUITER);

        companyA = companyRepository.save(Company.builder()
                .companyName("Acme Corp")
                .industry("Software")
                .location("Bengaluru")
                .companyEmail("hr@acmecorp.example")
                .status(CompanyStatus.APPROVED)
                .build());

        companyB = companyRepository.save(Company.builder()
                .companyName("Globex Tech")
                .industry("FinTech")
                .location("Hyderabad")
                .companyEmail("careers@globex.example")
                .status(CompanyStatus.PENDING)
                .build());

        recruiterCompanyRepository.save(RecruiterCompany.builder()
                .user(recruiterA).company(companyA).designation("HR Lead").build());
        recruiterCompanyRepository.save(RecruiterCompany.builder()
                .user(recruiterB).company(companyB).designation("Talent Partner").build());

        tpoToken = jwtService.generateToken(tpo);
        studentToken = jwtService.generateToken(student);
        recruiterAToken = jwtService.generateToken(recruiterA);
        recruiterBToken = jwtService.generateToken(recruiterB);
    }

    @Test
    void tpo_shouldCreateAndApproveCompany() throws Exception {
        CompanyRequest req = CompanyRequest.builder()
                .companyName("Nova Systems")
                .industry("Cloud")
                .description("Cloud infrastructure leader")
                .website("https://novasystems.example")
                .location("Pune")
                .companyEmail("jobs@novasystems.example")
                .contactNumber("+91-9876543210")
                .build();

        String response = mockMvc.perform(post("/api/tpo/companies")
                        .header("Authorization", "Bearer " + tpoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.companyName").value("Nova Systems"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(response).get("companyId").asLong();

        mockMvc.perform(patch("/api/tpo/companies/{id}/status", id)
                        .header("Authorization", "Bearer " + tpoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CompanyStatusUpdateRequest(CompanyStatus.APPROVED))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    void tpo_shouldRejectDuplicateCompanyName() throws Exception {
        CompanyRequest req = CompanyRequest.builder()
                .companyName("Acme Corp")
                .industry("Software")
                .companyEmail("other@acme.example")
                .build();

        mockMvc.perform(post("/api/tpo/companies")
                        .header("Authorization", "Bearer " + tpoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict());
    }

    @Test
    void tpo_shouldOnboardRecruiterForCompany() throws Exception {
        CreateRecruiterRequest req = CreateRecruiterRequest.builder()
                .name("New Recruiter")
                .email("new.recruiter@acmecorp.example")
                .password("StrongPass@123")
                .designation("Campus Recruiter")
                .build();

        mockMvc.perform(post("/api/tpo/companies/{id}/recruiters", companyA.getCompanyId())
                        .header("Authorization", "Bearer " + tpoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.companyId").value(companyA.getCompanyId()))
                .andExpect(jsonPath("$.recruiterEmail").value("new.recruiter@acmecorp.example"));
    }

    @Test
    void recruiter_shouldViewAndUpdateOnlyOwnCompany() throws Exception {
        mockMvc.perform(get("/api/recruiter/company")
                        .header("Authorization", "Bearer " + recruiterAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.companyName").value("Acme Corp"));

        mockMvc.perform(get("/api/recruiter/company")
                        .header("Authorization", "Bearer " + recruiterBToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.companyName").value("Globex Tech"));

        CompanyRequest updateReq = CompanyRequest.builder()
                .companyName("Acme Corp")
                .industry("Enterprise Software")
                .location("Mumbai")
                .companyEmail("talent@acmecorp.example")
                .build();

        mockMvc.perform(put("/api/recruiter/company")
                        .header("Authorization", "Bearer " + recruiterAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.industry").value("Enterprise Software"))
                .andExpect(jsonPath("$.location").value("Mumbai"))
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    void authorization_shouldBlockUnauthorizedRoles() throws Exception {
        mockMvc.perform(get("/api/tpo/companies")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/tpo/companies")
                        .header("Authorization", "Bearer " + recruiterAToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/recruiter/company")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());
    }

    private User createUser(String name, String email, Role role) {
        return userRepository.save(User.builder()
                .name(name)
                .email(email)
                .password(passwordEncoder.encode("Password@123"))
                .role(role)
                .active(true)
                .build());
    }
}
