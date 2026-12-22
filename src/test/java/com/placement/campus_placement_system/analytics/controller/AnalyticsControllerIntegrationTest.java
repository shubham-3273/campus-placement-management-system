package com.placement.campus_placement_system.analytics.controller;

import com.placement.campus_placement_system.auth.entity.User;
import com.placement.campus_placement_system.auth.enums.Role;
import com.placement.campus_placement_system.auth.repository.UserRepository;
import com.placement.campus_placement_system.auth.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AnalyticsControllerIntegrationTest {

    @Autowired private WebApplicationContext ctx;
    @Autowired private UserRepository userRepo;
    @Autowired private PasswordEncoder encoder;
    @Autowired private JwtService jwt;

    private MockMvc mvc;
    private String tpoToken, studentToken;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(ctx).apply(SecurityMockMvcConfigurers.springSecurity()).build();
        User tpo = userRepo.save(User.builder().name("TPO").email("tpo.ana@example.com")
                .password(encoder.encode("Pass@1234")).role(Role.TPO).active(true).build());
        User stu = userRepo.save(User.builder().name("Stu").email("stu.ana@example.com")
                .password(encoder.encode("Pass@1234")).role(Role.STUDENT).active(true).build());
        tpoToken = jwt.generateToken(tpo);
        studentToken = jwt.generateToken(stu);
    }

    @Test
    void tpo_canFetchAllAnalyticsEndpointsAndStudentIsBlocked() throws Exception {
        mvc.perform(get("/api/tpo/analytics/dashboard").header("Authorization", "Bearer " + tpoToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRegisteredStudents").isNumber())
                .andExpect(jsonPath("$.placementPercentage").isNumber());

        mvc.perform(get("/api/tpo/analytics/branch-wise").header("Authorization", "Bearer " + tpoToken))
                .andExpect(status().isOk());

        mvc.perform(get("/api/tpo/analytics/company-wise").header("Authorization", "Bearer " + tpoToken))
                .andExpect(status().isOk());

        mvc.perform(get("/api/tpo/analytics/recruitment-funnel").header("Authorization", "Bearer " + tpoToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(10));

        mvc.perform(get("/api/tpo/analytics/job-statistics").header("Authorization", "Bearer " + tpoToken))
                .andExpect(status().isOk());

        mvc.perform(get("/api/tpo/students").header("Authorization", "Bearer " + tpoToken))
                .andExpect(status().isOk());

        mvc.perform(get("/api/tpo/analytics/dashboard").header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());
    }
}
