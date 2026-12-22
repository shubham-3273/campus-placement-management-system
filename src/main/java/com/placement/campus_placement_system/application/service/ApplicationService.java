package com.placement.campus_placement_system.application.service;

import com.placement.campus_placement_system.application.dto.request.UpdateApplicationStatusRequest;
import com.placement.campus_placement_system.application.dto.response.ApplicationResponse;
import com.placement.campus_placement_system.application.entity.Application;
import com.placement.campus_placement_system.application.enums.ApplicationStatus;
import com.placement.campus_placement_system.application.repository.ApplicationRepository;
import com.placement.campus_placement_system.auth.enums.Role;
import com.placement.campus_placement_system.auth.security.CustomUserDetails;
import com.placement.campus_placement_system.company.entity.Company;
import com.placement.campus_placement_system.company.service.CompanyService;
import com.placement.campus_placement_system.eligibility.dto.response.EligibilityCheckResponse;
import com.placement.campus_placement_system.eligibility.service.EligibilityService;
import com.placement.campus_placement_system.exception.BusinessRuleException;
import com.placement.campus_placement_system.exception.ConflictException;
import com.placement.campus_placement_system.exception.ResourceNotFoundException;
import com.placement.campus_placement_system.job.entity.Job;
import com.placement.campus_placement_system.job.enums.JobStatus;
import com.placement.campus_placement_system.job.repository.JobRepository;
import com.placement.campus_placement_system.notification.enums.NotificationType;
import com.placement.campus_placement_system.notification.event.NotificationEvent;
import com.placement.campus_placement_system.student.entity.Student;
import com.placement.campus_placement_system.student.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;
    private final JobRepository jobRepository;
    private final EligibilityService eligibilityService;
    private final CompanyService companyService;
    private final ResumeStorageService resumeStorageService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public ApplicationResponse applyForJob(Long userId, Long jobId, MultipartFile resumeFile) {
        Application saved = applyForJobEntity(userId, jobId, resumeFile);
        return toResponse(saved);
    }

    @Transactional
    public Application applyForJobEntity(Long userId, Long jobId, MultipartFile resumeFile) {
        Student student = studentRepository.findWithUserByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Please complete your student profile before applying"));

        Job job = jobRepository.findWithCompanyById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + jobId));

        if (job.getJobStatus() != JobStatus.APPROVED) {
            throw new BusinessRuleException("This job posting is not open for applications");
        }
        if (job.getApplicationDeadline().isBefore(LocalDateTime.now())) {
            throw new BusinessRuleException("Application deadline has passed for this job");
        }
        if (applicationRepository.existsByStudent_StudentIdAndJob_JobId(student.getStudentId(), job.getJobId())) {
            throw new ConflictException("You have already applied for this job");
        }

        EligibilityCheckResponse eligibility = eligibilityService.checkStudentEligibilityForJob(userId, jobId);
        if (!eligibility.isEligible()) {
            throw new BusinessRuleException("Not eligible to apply: " + String.join("; ", eligibility.getReasons()));
        }

        String storedName = null;
        String originalName = null;
        if (resumeFile != null && !resumeFile.isEmpty()) {
            ResumeStorageService.StoredFile stored = resumeStorageService.storePdf(resumeFile);
            storedName = stored.storedFileName();
            originalName = stored.originalFileName();
        }

        Application application = Application.builder()
                .student(student)
                .job(job)
                .appliedAt(LocalDateTime.now())
                .applicationStatus(ApplicationStatus.APPLIED)
                .resumePath(storedName)
                .resumeOriginalName(originalName)
                .build();

        Application saved = applicationRepository.save(application);
        eventPublisher.publishEvent(new NotificationEvent(
                userId,
                "Application Submitted",
                "Your application for '" + job.getJobTitle() + "' at " + job.getCompany().getCompanyName() + " has been submitted.",
                NotificationType.APPLICATION_SUBMITTED,
                "APP_SUBMITTED_" + saved.getApplicationId()
        ));
        log.info("Student userId={} applied to jobId={}, applicationId={}", userId, jobId, saved.getApplicationId());
        return saved;
    }

    @Transactional
    public ApplicationResponse uploadResume(Long userId, Long applicationId, MultipartFile file) {
        Application application = findFullById(applicationId);
        if (!application.getStudent().getUser().getUserId().equals(userId)) {
            throw new AccessDeniedException("You can only upload resumes for your own applications");
        }
        ResumeStorageService.StoredFile stored = resumeStorageService.storePdf(file);
        application.setResumePath(stored.storedFileName());
        application.setResumeOriginalName(stored.originalFileName());
        return toResponse(applicationRepository.save(application));
    }

    @Transactional(readOnly = true)
    public Page<ApplicationResponse> getStudentApplications(Long userId, Pageable pageable) {
        return applicationRepository.findByStudentUserId(userId, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ApplicationResponse getStudentApplicationById(Long userId, Long applicationId) {
        Application application = findFullById(applicationId);
        if (!application.getStudent().getUser().getUserId().equals(userId)) {
            throw new AccessDeniedException("You can only view your own applications");
        }
        return toResponse(application);
    }

    @Transactional
    public ApplicationResponse respondToOffer(Long userId, Long applicationId, boolean accept) {
        Application application = findFullById(applicationId);
        if (!application.getStudent().getUser().getUserId().equals(userId)) {
            throw new AccessDeniedException("You can only respond to your own job offers");
        }
        if (application.getApplicationStatus() != ApplicationStatus.OFFERED) {
            throw new BusinessRuleException("Offer response is only allowed when application status is OFFERED");
        }
        application.setApplicationStatus(accept ? ApplicationStatus.ACCEPTED : ApplicationStatus.DECLINED);
        return toResponse(applicationRepository.save(application));
    }

    @Transactional(readOnly = true)
    public Page<ApplicationResponse> getJobApplicationsForRecruiter(
            Long recruiterUserId,
            Long jobId,
            ApplicationStatus status,
            Pageable pageable
    ) {
        Company company = companyService.getCompanyEntityForRecruiter(recruiterUserId);
        Job job = jobRepository.findWithCompanyById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + jobId));
        if (!job.getCompany().getCompanyId().equals(company.getCompanyId())) {
            throw new AccessDeniedException("You can only view applicants for your own company's jobs");
        }
        return applicationRepository.findByJobIdAndStatus(jobId, status, pageable).map(this::toResponse);
    }

    @Transactional
    public Application updateStatusEntity(Long recruiterUserId, Long applicationId, UpdateApplicationStatusRequest request) {
        Company company = companyService.getCompanyEntityForRecruiter(recruiterUserId);
        Application application = findFullById(applicationId);
        if (!application.getJob().getCompany().getCompanyId().equals(company.getCompanyId())) {
            throw new AccessDeniedException("You can only update applications for your own company's jobs");
        }
        ApplicationStatus current = application.getApplicationStatus();
        ApplicationStatus target = request.getStatus();
        if (!current.canTransitionTo(target)) {
            throw new BusinessRuleException("Invalid status transition from " + current + " to " + target);
        }
        application.setApplicationStatus(target);
        if (request.getRemarks() != null) {
            application.setRecruiterRemarks(request.getRemarks().trim());
        }
        Application saved = applicationRepository.save(application);
        NotificationType type = target == ApplicationStatus.OFFERED
                ? NotificationType.OFFER_RECEIVED
                : NotificationType.APPLICATION_STATUS_CHANGED;
        String title = target == ApplicationStatus.OFFERED
                ? "Job Offer Received!"
                : "Application Status Updated";
        String msg = target == ApplicationStatus.OFFERED
                ? "Congratulations! You have received an offer for '" + saved.getJob().getJobTitle()
                    + "' at " + saved.getJob().getCompany().getCompanyName() + "."
                : "Your application for '" + saved.getJob().getJobTitle()
                    + "' at " + saved.getJob().getCompany().getCompanyName()
                    + " moved to status: " + target + ".";
        eventPublisher.publishEvent(new NotificationEvent(
                saved.getStudent().getUser().getUserId(),
                title,
                msg,
                type,
                "APP_STATUS_" + saved.getApplicationId() + "_" + target
        ));
        return saved;
    }

    @Transactional
    public ApplicationResponse updateApplicationStatus(
            Long recruiterUserId,
            Long applicationId,
            UpdateApplicationStatusRequest request
    ) {
        return toResponse(updateStatusEntity(recruiterUserId, applicationId, request));
    }

    @Transactional(readOnly = true)
    public Page<ApplicationResponse> getAllApplicationsForTpo(
            ApplicationStatus status,
            String branch,
            Long jobId,
            Pageable pageable
    ) {
        String cleanBranch = (branch != null && !branch.isBlank()) ? branch.trim() : null;
        return applicationRepository.findAllFiltered(status, cleanBranch, jobId, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ResumeDownload downloadResume(CustomUserDetails currentUser, Long applicationId) {
        Application application = findFullById(applicationId);
        boolean allowed = false;
        if (currentUser.getRole() == Role.TPO) {
            allowed = true;
        } else if (currentUser.getRole() == Role.STUDENT) {
            allowed = application.getStudent().getUser().getUserId().equals(currentUser.getUserId());
        } else if (currentUser.getRole() == Role.RECRUITER) {
            Company company = companyService.getCompanyEntityForRecruiter(currentUser.getUserId());
            allowed = application.getJob().getCompany().getCompanyId().equals(company.getCompanyId());
        }
        if (!allowed) {
            throw new AccessDeniedException("You do not have permission to download this resume");
        }
        Resource resource = resumeStorageService.loadAsResource(application.getResumePath());
        String filename = application.getResumeOriginalName() != null ? application.getResumeOriginalName() : "resume.pdf";
        return new ResumeDownload(resource, filename);
    }

    @Transactional(readOnly = true)
    public Application findFullById(Long applicationId) {
        return applicationRepository.findWithFullDetailsById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + applicationId));
    }

    public ApplicationResponse toResponse(Application a) {
        Student s = a.getStudent();
        Job j = a.getJob();
        return ApplicationResponse.builder()
                .applicationId(a.getApplicationId())
                .studentId(s.getStudentId())
                .studentName(s.getUser().getName())
                .studentEmail(s.getUser().getEmail())
                .rollNumber(s.getRollNumber())
                .branch(s.getBranch())
                .cgpa(s.getCgpa())
                .activeBacklogs(s.getActiveBacklogs())
                .jobId(j.getJobId())
                .jobTitle(j.getJobTitle())
                .companyId(j.getCompany().getCompanyId())
                .companyName(j.getCompany().getCompanyName())
                .salaryPackage(j.getSalaryPackage())
                .appliedAt(a.getAppliedAt())
                .applicationStatus(a.getApplicationStatus())
                .hasResume(a.getResumePath() != null && !a.getResumePath().isBlank())
                .resumeOriginalName(a.getResumeOriginalName())
                .recruiterRemarks(a.getRecruiterRemarks())
                .createdAt(a.getCreatedAt())
                .updatedAt(a.getUpdatedAt())
                .build();
    }

    public record ResumeDownload(Resource resource, String originalFilename) {
    }
}
