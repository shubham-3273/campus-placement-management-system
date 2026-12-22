package com.placement.campus_placement_system.notification.controller;

import com.placement.campus_placement_system.auth.entity.User;
import com.placement.campus_placement_system.auth.enums.Role;
import com.placement.campus_placement_system.auth.repository.UserRepository;
import com.placement.campus_placement_system.auth.security.JwtService;
import com.placement.campus_placement_system.notification.dto.request.AnnouncementRequest;
import com.placement.campus_placement_system.notification.enums.NotificationType;
import com.placement.campus_placement_system.notification.event.NotificationEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class NotificationControllerIntegrationTest {

    @Autowired private WebApplicationContext ctx;
    @Autowired private ObjectMapper mapper;
    @Autowired private UserRepository userRepo;
    @Autowired private PasswordEncoder encoder;
    @Autowired private JwtService jwt;
    @Autowired private ApplicationEventPublisher eventPublisher;

    private MockMvc mvc;
    private User tpo, student;
    private String tpoToken, studentToken;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(ctx).apply(SecurityMockMvcConfigurers.springSecurity()).build();
        tpo = userRepo.save(User.builder().name("TPO").email("tpo.notif@example.com")
                .password(encoder.encode("Pass@1234")).role(Role.TPO).active(true).build());
        student = userRepo.save(User.builder().name("Stu").email("stu.notif@example.com")
                .password(encoder.encode("Pass@1234")).role(Role.STUDENT).active(true).build());
        tpoToken = jwt.generateToken(tpo);
        studentToken = jwt.generateToken(student);
    }

    @Test
    void notifications_dedupEventAnnouncementAndMarkRead() throws Exception {
        // Publish duplicate event twice — should only store once
        NotificationEvent ev = new NotificationEvent(
                student.getUserId(), "Test Alert", "Hello!", NotificationType.SYSTEM, "DEDUP_TEST_1"
        );
        eventPublisher.publishEvent(ev);
        eventPublisher.publishEvent(ev);

        mvc.perform(get("/api/notifications/unread-count").header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unreadCount").value(1));

        // Publish announcement for STUDENT role
        AnnouncementRequest ann = AnnouncementRequest.builder()
                .title("Placement Drive Kickoff")
                .message("Pre-placement talk on Monday at 10 AM.")
                .targetRole("STUDENT")
                .build();

        mvc.perform(post("/api/tpo/announcements")
                        .header("Authorization", "Bearer " + tpoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(ann)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Placement Drive Kickoff"));

        mvc.perform(get("/api/notifications/unread-count").header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unreadCount").value(2));

        // Mark all as read
        mvc.perform(patch("/api/notifications/read-all").header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.markedRead").value(2));

        mvc.perform(get("/api/notifications/unread-count").header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unreadCount").value(0));

        // Student sees announcement
        mvc.perform(get("/api/announcements").header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Placement Drive Kickoff"));
    }
}
