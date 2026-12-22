package com.placement.campus_placement_system.job.service;

import com.placement.campus_placement_system.company.entity.Company;
import com.placement.campus_placement_system.company.enums.CompanyStatus;
import com.placement.campus_placement_system.company.repository.RecruiterCompanyRepository;
import com.placement.campus_placement_system.company.service.CompanyService;
import com.placement.campus_placement_system.exception.BusinessRuleException;
import com.placement.campus_placement_system.exception.ResourceNotFoundException;
import com.placement.campus_placement_system.job.dto.request.JobRequest;
import com.placement.campus_placement_system.job.dto.response.JobResponse;
import com.placement.campus_placement_system.job.entity.Job;
import com.placement.campus_placement_system.job.enums.JobStatus;
import com.placement.campus_placement_system.job.enums.JobType;
import com.placement.campus_placement_system.job.repository.JobRepository;
import com.placement.campus_placement_system.notification.enums.NotificationType;
import com.placement.campus_placement_system.notification.event.NotificationEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Manages job posting creation, lifecycle approvals, ownership verification, and student browsing.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;
    private final CompanyService companyService;
    private final RecruiterCompanyRepository recruiterCompanyRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public JobResponse createJob(Long recruiterUserId, JobRequest request) {
        Company company = companyService.getCompanyEntityForRecruiter(recruiterUserId);
        if (company.getStatus() == CompanyStatus.DEACTIVATED) {
            throw new BusinessRuleException("Deactivated companies cannot create new job postings");
        }

        Job job = Job.builder()
                .company(company)
                .jobTitle(request.getJobTitle().trim())
                .jobDescription(request.getJobDescription().trim())
                .jobType(request.getJobType())
                .jobLocation(request.getJobLocation().trim())
                .salaryPackage(request.getSalaryPackage())
                .minimumCgpa(request.getMinimumCgpa())
                .maximumBacklogs(request.getMaximumBacklogs())
                .eligibleBranches(request.getEligibleBranches().trim())
                .graduationYear(request.getGraduationYear())
                .applicationDeadline(request.getApplicationDeadline())
                .jobStatus(JobStatus.DRAFT)
                .build();

        Job saved = jobRepository.save(job);
        log.info("Recruiter userId={} created draft job id={} for companyId={}",
                recruiterUserId, saved.getJobId(), company.getCompanyId());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<JobResponse> getRecruiterJobs(Long recruiterUserId, JobStatus status, Pageable pageable) {
        Company company = companyService.getCompanyEntityForRecruiter(recruiterUserId);
        return jobRepository.findByCompanyIdAndStatus(company.getCompanyId(), status, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public JobResponse getRecruiterJobById(Long recruiterUserId, Long jobId) {
        Job job = findOwnedJob(recruiterUserId, jobId);
        return toResponse(job);
    }

    @Transactional
    public JobResponse updateJob(Long recruiterUserId, Long jobId, JobRequest request) {
        Job job = findOwnedJob(recruiterUserId, jobId);
        if (job.getJobStatus() != JobStatus.DRAFT && job.getJobStatus() != JobStatus.REJECTED) {
            throw new BusinessRuleException("Only DRAFT or REJECTED jobs can be edited");
        }

        job.setJobTitle(request.getJobTitle().trim());
        job.setJobDescription(request.getJobDescription().trim());
        job.setJobType(request.getJobType());
        job.setJobLocation(request.getJobLocation().trim());
        job.setSalaryPackage(request.getSalaryPackage());
        job.setMinimumCgpa(request.getMinimumCgpa());
        job.setMaximumBacklogs(request.getMaximumBacklogs());
        job.setEligibleBranches(request.getEligibleBranches().trim());
        job.setGraduationYear(request.getGraduationYear());
        job.setApplicationDeadline(request.getApplicationDeadline());
        job.setRejectionReason(null);

        Job saved = jobRepository.save(job);
        log.info("Updated job id={} by recruiter userId={}", saved.getJobId(), recruiterUserId);
        return toResponse(saved);
    }

    @Transactional
    public JobResponse submitJobForApproval(Long recruiterUserId, Long jobId) {
        Job job = findOwnedJob(recruiterUserId, jobId);
        if (job.getCompany().getStatus() != CompanyStatus.APPROVED) {
            throw new BusinessRuleException("Company must be APPROVED by TPO before submitting jobs for approval");
        }
        if (job.getJobStatus() != JobStatus.DRAFT && job.getJobStatus() != JobStatus.REJECTED) {
            throw new BusinessRuleException("Only DRAFT or REJECTED jobs can be submitted for approval");
        }

        job.setJobStatus(JobStatus.PENDING_APPROVAL);
        job.setRejectionReason(null);
        Job saved = jobRepository.save(job);
        log.info("Submitted job id={} for TPO approval", saved.getJobId());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<JobResponse> getAllJobsForTpo(JobStatus status, String search, Pageable pageable) {
        return jobRepository.searchAllJobs(status, trimToNull(search), pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<JobResponse> getPendingJobsForTpo(Pageable pageable) {
        return jobRepository.searchAllJobs(JobStatus.PENDING_APPROVAL, null, pageable)
                .map(this::toResponse);
    }

    @Transactional
    public Job approveJobEntity(Long jobId) {
        Job job = findJobWithCompanyOrThrow(jobId);
        if (job.getJobStatus() != JobStatus.PENDING_APPROVAL) {
            throw new BusinessRuleException("Only PENDING_APPROVAL jobs can be approved");
        }
        job.setJobStatus(JobStatus.APPROVED);
        job.setRejectionReason(null);
        Job saved = jobRepository.save(job);
        recruiterCompanyRepository.findAllWithDetailsByCompanyId(saved.getCompany().getCompanyId())
                .forEach(rc -> eventPublisher.publishEvent(new NotificationEvent(
                        rc.getUser().getUserId(),
                        "Job Posting Approved",
                        "Your job posting '" + saved.getJobTitle() + "' has been approved by the TPO and is now visible to students.",
                        NotificationType.JOB_APPROVED,
                        "JOB_APPROVED_" + saved.getJobId() + "_U_" + rc.getUser().getUserId()
                )));
        log.info("TPO approved job id={}", saved.getJobId());
        return saved;
    }

    @Transactional
    public JobResponse approveJob(Long jobId) {
        return toResponse(approveJobEntity(jobId));
    }

    @Transactional
    public JobResponse rejectJob(Long jobId, String reason) {
        Job job = findJobWithCompanyOrThrow(jobId);
        if (job.getJobStatus() != JobStatus.PENDING_APPROVAL) {
            throw new BusinessRuleException("Only PENDING_APPROVAL jobs can be rejected");
        }
        job.setJobStatus(JobStatus.REJECTED);
        job.setRejectionReason(trimToNull(reason));
        Job saved = jobRepository.save(job);
        log.info("TPO rejected job id={}", saved.getJobId());
        return toResponse(saved);
    }

    @Transactional
    public JobResponse closeJob(Long jobId) {
        Job job = findJobWithCompanyOrThrow(jobId);
        if (job.getJobStatus() != JobStatus.APPROVED) {
            throw new BusinessRuleException("Only APPROVED jobs can be closed");
        }
        job.setJobStatus(JobStatus.CLOSED);
        Job saved = jobRepository.save(job);
        log.info("TPO closed job id={}", saved.getJobId());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<JobResponse> getApprovedJobsForStudents(String search, JobType jobType, String branch, Pageable pageable) {
        return jobRepository.searchApprovedJobs(trimToNull(search), jobType, trimToNull(branch), pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public JobResponse getApprovedJobById(Long jobId) {
        Job job = findJobWithCompanyOrThrow(jobId);
        if (job.getJobStatus() != JobStatus.APPROVED) {
            throw new ResourceNotFoundException("Approved job not found with id: " + jobId);
        }
        return toResponse(job);
    }

    @Transactional(readOnly = true)
    public Job findJobWithCompanyOrThrow(Long jobId) {
        return jobRepository.findWithCompanyById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + jobId));
    }

    @Transactional(readOnly = true)
    public Job findOwnedJob(Long recruiterUserId, Long jobId) {
        Company company = companyService.getCompanyEntityForRecruiter(recruiterUserId);
        Job job = findJobWithCompanyOrThrow(jobId);
        if (!job.getCompany().getCompanyId().equals(company.getCompanyId())) {
            throw new AccessDeniedException("You do not have permission to access this job posting");
        }
        return job;
    }

    public JobResponse toResponse(Job job) {
        Company company = job.getCompany();
        return JobResponse.builder()
                .jobId(job.getJobId())
                .companyId(company.getCompanyId())
                .companyName(company.getCompanyName())
                .companyIndustry(company.getIndustry())
                .jobTitle(job.getJobTitle())
                .jobDescription(job.getJobDescription())
                .jobType(job.getJobType())
                .jobLocation(job.getJobLocation())
                .salaryPackage(job.getSalaryPackage())
                .minimumCgpa(job.getMinimumCgpa())
                .maximumBacklogs(job.getMaximumBacklogs())
                .eligibleBranches(job.getEligibleBranches())
                .graduationYear(job.getGraduationYear())
                .applicationDeadline(job.getApplicationDeadline())
                .jobStatus(job.getJobStatus())
                .rejectionReason(job.getRejectionReason())
                .createdAt(job.getCreatedAt())
                .updatedAt(job.getUpdatedAt())
                .build();
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
