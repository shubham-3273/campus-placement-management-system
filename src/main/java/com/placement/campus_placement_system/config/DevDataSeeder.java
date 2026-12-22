package com.placement.campus_placement_system.config;

import com.placement.campus_placement_system.application.entity.Application;
import com.placement.campus_placement_system.application.enums.ApplicationStatus;
import com.placement.campus_placement_system.application.repository.ApplicationRepository;
import com.placement.campus_placement_system.auth.entity.User;
import com.placement.campus_placement_system.auth.enums.Role;
import com.placement.campus_placement_system.auth.repository.UserRepository;
import com.placement.campus_placement_system.company.entity.Company;
import com.placement.campus_placement_system.company.entity.RecruiterCompany;
import com.placement.campus_placement_system.company.enums.CompanyStatus;
import com.placement.campus_placement_system.company.repository.CompanyRepository;
import com.placement.campus_placement_system.company.repository.RecruiterCompanyRepository;
import com.placement.campus_placement_system.eligibility.entity.EligibilityCriteria;
import com.placement.campus_placement_system.eligibility.repository.EligibilityCriteriaRepository;
import com.placement.campus_placement_system.job.entity.Job;
import com.placement.campus_placement_system.job.enums.JobStatus;
import com.placement.campus_placement_system.job.enums.JobType;
import com.placement.campus_placement_system.job.repository.JobRepository;
import com.placement.campus_placement_system.notification.entity.Announcement;
import com.placement.campus_placement_system.notification.repository.AnnouncementRepository;
import com.placement.campus_placement_system.recruitment.entity.ApplicationRound;
import com.placement.campus_placement_system.recruitment.entity.RecruitmentRound;
import com.placement.campus_placement_system.recruitment.enums.RoundResult;
import com.placement.campus_placement_system.recruitment.enums.RoundStatus;
import com.placement.campus_placement_system.recruitment.enums.RoundType;
import com.placement.campus_placement_system.recruitment.repository.ApplicationRoundRepository;
import com.placement.campus_placement_system.recruitment.repository.RecruitmentRoundRepository;
import com.placement.campus_placement_system.student.entity.Student;
import com.placement.campus_placement_system.student.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Idempotent development-only seed data loader. Activated exclusively with
 * spring.profiles.active=dev. Uses DEV_SEED_PASSWORD environment variable (never hardcoded in prod).
 */
@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DevDataSeeder implements ApplicationRunner {

    private final UserRepository userRepo;
    private final StudentRepository studentRepo;
    private final CompanyRepository companyRepo;
    private final RecruiterCompanyRepository rcRepo;
    private final JobRepository jobRepo;
    private final EligibilityCriteriaRepository ecRepo;
    private final ApplicationRepository appRepo;
    private final RecruitmentRoundRepository roundRepo;
    private final ApplicationRoundRepository appRoundRepo;
    private final AnnouncementRepository announcementRepo;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.password:}")
    private String seedPassword;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepo.existsByEmailIgnoreCase("tpo@campus.edu")) {
            log.info("Dev seed data already exists; skipping.");
            return;
        }
        String rawPass = (seedPassword != null && !seedPassword.isBlank()) ? seedPassword : "DevPassword@123";
        String hashed = passwordEncoder.encode(rawPass);

        User tpo = userRepo.save(User.builder().name("Dr. Priya Sharma").email("tpo@campus.edu")
                .password(hashed).role(Role.TPO).active(true).build());
        User stu1User = userRepo.save(User.builder().name("Aarav Patel").email("aarav@campus.edu")
                .password(hashed).role(Role.STUDENT).active(true).build());
        User stu2User = userRepo.save(User.builder().name("Ananya Verma").email("ananya@campus.edu")
                .password(hashed).role(Role.STUDENT).active(true).build());
        User stu3User = userRepo.save(User.builder().name("Rohan Gupta").email("rohan@campus.edu")
                .password(hashed).role(Role.STUDENT).active(true).build());
        User rec1User = userRepo.save(User.builder().name("Meera Nair").email("meera@techpulse.example")
                .password(hashed).role(Role.RECRUITER).active(true).build());
        User rec2User = userRepo.save(User.builder().name("Vikram Rao").email("vikram@cloudmatrix.example")
                .password(hashed).role(Role.RECRUITER).active(true).build());

        Student stu1 = studentRepo.save(Student.builder().user(stu1User).rollNumber("2026CS001")
                .phoneNumber("+91-9876543210").branch("Computer Science").graduationYear(2026)
                .cgpa(new BigDecimal("8.92")).activeBacklogs(0).dateOfBirth(LocalDate.of(2004, 3, 15)).build());
        Student stu2 = studentRepo.save(Student.builder().user(stu2User).rollNumber("2026IT002")
                .phoneNumber("+91-9876543211").branch("Information Technology").graduationYear(2026)
                .cgpa(new BigDecimal("8.45")).activeBacklogs(0).dateOfBirth(LocalDate.of(2004, 7, 22)).build());
        studentRepo.save(Student.builder().user(stu3User).rollNumber("2026ME003")
                .phoneNumber("+91-9876543212").branch("Mechanical Engineering").graduationYear(2026)
                .cgpa(new BigDecimal("7.10")).activeBacklogs(1).dateOfBirth(LocalDate.of(2003, 11, 5)).build());

        Company techPulse = companyRepo.save(Company.builder().companyName("TechPulse Systems")
                .industry("Enterprise Software").description("Global product engineering company.")
                .website("https://techpulse.example").location("Bengaluru")
                .companyEmail("campus@techpulse.example").contactNumber("+91-80-40001122")
                .status(CompanyStatus.APPROVED).build());
        Company cloudMatrix = companyRepo.save(Company.builder().companyName("CloudMatrix AI")
                .industry("Cloud & AI").description("Next-gen cloud infrastructure and ML platforms.")
                .website("https://cloudmatrix.example").location("Hyderabad")
                .companyEmail("hiring@cloudmatrix.example").contactNumber("+91-40-50002233")
                .status(CompanyStatus.APPROVED).build());
        companyRepo.save(Company.builder().companyName("FinBridge Capital")
                .industry("FinTech").description("Digital payments and analytics.")
                .website("https://finbridge.example").location("Mumbai")
                .companyEmail("talent@finbridge.example").status(CompanyStatus.PENDING).build());

        rcRepo.save(RecruiterCompany.builder().user(rec1User).company(techPulse).designation("University Recruiting Lead").build());
        rcRepo.save(RecruiterCompany.builder().user(rec2User).company(cloudMatrix).designation("Campus Hiring Manager").build());

        ecRepo.save(EligibilityCriteria.builder().criteriaName("2026 Campus Placement Policy")
                .minimumCgpa(new BigDecimal("6.50")).maximumBacklogs(1).eligibleBranches("ALL")
                .graduationYear(2026).requireCompleteProfile(true).minimumProfileCompletion(100)
                .active(true).description("Baseline policy for graduating batch 2026.").build());

        Job job1 = jobRepo.save(Job.builder().company(techPulse).jobTitle("Software Development Engineer I")
                .jobDescription("Work on Java, Spring Boot microservices, React dashboards, and distributed databases.")
                .jobType(JobType.FULL_TIME).jobLocation("Bengaluru").salaryPackage(new BigDecimal("1800000.00"))
                .minimumCgpa(new BigDecimal("7.50")).maximumBacklogs(0)
                .eligibleBranches("Computer Science,Information Technology,ECE")
                .graduationYear(2026).applicationDeadline(LocalDateTime.now().plusDays(30))
                .jobStatus(JobStatus.APPROVED).build());
        Job job2 = jobRepo.save(Job.builder().company(cloudMatrix).jobTitle("Cloud Platform Intern")
                .jobDescription("6-month internship building Kubernetes automation and observability pipelines.")
                .jobType(JobType.INTERNSHIP).jobLocation("Hyderabad").salaryPackage(new BigDecimal("75000.00"))
                .minimumCgpa(new BigDecimal("7.00")).maximumBacklogs(0)
                .eligibleBranches("Computer Science,Information Technology")
                .graduationYear(2026).applicationDeadline(LocalDateTime.now().plusDays(25))
                .jobStatus(JobStatus.APPROVED).build());
        jobRepo.save(Job.builder().company(techPulse).jobTitle("Site Reliability Engineer")
                .jobDescription("Ensure high availability, incident response, and CI/CD reliability.")
                .jobType(JobType.FULL_TIME).jobLocation("Pune").salaryPackage(new BigDecimal("1400000.00"))
                .minimumCgpa(new BigDecimal("7.00")).maximumBacklogs(1).eligibleBranches("ALL")
                .graduationYear(2026).applicationDeadline(LocalDateTime.now().plusDays(40))
                .jobStatus(JobStatus.PENDING_APPROVAL).build());

        Application app1 = appRepo.save(Application.builder().student(stu1).job(job1)
                .applicationStatus(ApplicationStatus.SHORTLISTED).recruiterRemarks("Strong backend projects").build());
        appRepo.save(Application.builder().student(stu2).job(job2)
                .applicationStatus(ApplicationStatus.OFFERED).recruiterRemarks("Excellent cloud assessment").build());

        RecruitmentRound r1 = roundRepo.save(RecruitmentRound.builder().job(job1).roundName("Online Coding Assessment")
                .roundType(RoundType.ONLINE_ASSESSMENT).description("90-minute DSA and SQL assessment.")
                .scheduledAt(LocalDateTime.now().plusDays(5)).meetingLink("https://assess.example.com/tp-2026")
                .roundOrder(1).status(RoundStatus.SCHEDULED).build());
        appRoundRepo.save(ApplicationRound.builder().application(app1).round(r1)
                .result(RoundResult.PASSED).marks(new BigDecimal("92.00")).feedback("Top 10% score")
                .evaluatedAt(LocalDateTime.now()).build());

        announcementRepo.save(Announcement.builder().createdBy(tpo)
                .title("Welcome to Campus Placement Season 2026")
                .message("Please ensure your academic profile is 100% complete and keep your PDF resume ready.")
                .targetRole("ALL").build());

        log.info("Development seed data loaded successfully (tpo@campus.edu, aarav@campus.edu, meera@techpulse.example).");
    }
}
