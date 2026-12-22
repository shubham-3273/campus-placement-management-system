package com.placement.campus_placement_system.eligibility.service;

import com.placement.campus_placement_system.eligibility.dto.request.EligibilityCriteriaRequest;
import com.placement.campus_placement_system.eligibility.dto.response.EligibilityCheckResponse;
import com.placement.campus_placement_system.eligibility.dto.response.EligibilityCriteriaResponse;
import com.placement.campus_placement_system.eligibility.entity.EligibilityCriteria;
import com.placement.campus_placement_system.eligibility.repository.EligibilityCriteriaRepository;
import com.placement.campus_placement_system.exception.ConflictException;
import com.placement.campus_placement_system.exception.ResourceNotFoundException;
import com.placement.campus_placement_system.job.entity.Job;
import com.placement.campus_placement_system.job.enums.JobStatus;
import com.placement.campus_placement_system.job.repository.JobRepository;
import com.placement.campus_placement_system.student.dto.response.ProfileCompletionResponse;
import com.placement.campus_placement_system.student.entity.Student;
import com.placement.campus_placement_system.student.repository.StudentRepository;
import com.placement.campus_placement_system.student.service.StudentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Reusable placement eligibility engine evaluating student profiles against both
 * job-specific criteria and active TPO global placement policies.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EligibilityService {

    private final EligibilityCriteriaRepository criteriaRepository;
    private final StudentRepository studentRepository;
    private final StudentService studentService;
    private final JobRepository jobRepository;

    @Transactional
    public EligibilityCriteriaResponse createCriteria(EligibilityCriteriaRequest request) {
        String name = request.getCriteriaName().trim();
        if (criteriaRepository.existsByCriteriaNameIgnoreCase(name)) {
            throw new ConflictException("Eligibility criteria with this name already exists");
        }
        EligibilityCriteria criteria = EligibilityCriteria.builder()
                .criteriaName(name)
                .minimumCgpa(request.getMinimumCgpa())
                .maximumBacklogs(request.getMaximumBacklogs())
                .eligibleBranches(request.getEligibleBranches().trim())
                .graduationYear(request.getGraduationYear())
                .requireCompleteProfile(Boolean.TRUE.equals(request.getRequireCompleteProfile()))
                .minimumProfileCompletion(request.getMinimumProfileCompletion() != null ? request.getMinimumProfileCompletion() : 100)
                .active(request.getActive() == null || request.getActive())
                .description(request.getDescription() != null ? request.getDescription().trim() : null)
                .build();
        return toCriteriaResponse(criteriaRepository.save(criteria));
    }

    @Transactional
    public EligibilityCriteriaResponse updateCriteria(Long criteriaId, EligibilityCriteriaRequest request) {
        EligibilityCriteria criteria = criteriaRepository.findById(criteriaId)
                .orElseThrow(() -> new ResourceNotFoundException("Eligibility criteria not found with id: " + criteriaId));
        String name = request.getCriteriaName().trim();
        if (!name.equalsIgnoreCase(criteria.getCriteriaName())
                && criteriaRepository.existsByCriteriaNameIgnoreCaseAndCriteriaIdNot(name, criteriaId)) {
            throw new ConflictException("Eligibility criteria with this name already exists");
        }
        criteria.setCriteriaName(name);
        criteria.setMinimumCgpa(request.getMinimumCgpa());
        criteria.setMaximumBacklogs(request.getMaximumBacklogs());
        criteria.setEligibleBranches(request.getEligibleBranches().trim());
        criteria.setGraduationYear(request.getGraduationYear());
        criteria.setRequireCompleteProfile(Boolean.TRUE.equals(request.getRequireCompleteProfile()));
        criteria.setMinimumProfileCompletion(request.getMinimumProfileCompletion() != null ? request.getMinimumProfileCompletion() : 100);
        criteria.setActive(request.getActive() == null || request.getActive());
        criteria.setDescription(request.getDescription() != null ? request.getDescription().trim() : null);
        return toCriteriaResponse(criteriaRepository.save(criteria));
    }

    @Transactional(readOnly = true)
    public List<EligibilityCriteriaResponse> getAllCriteria() {
        return criteriaRepository.findAll().stream().map(this::toCriteriaResponse).toList();
    }

    @Transactional(readOnly = true)
    public EligibilityCheckResponse checkStudentEligibilityForJob(Long userId, Long jobId) {
        Job job = jobRepository.findWithCompanyById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + jobId));
        if (job.getJobStatus() != JobStatus.APPROVED) {
            throw new ResourceNotFoundException("Approved job not found with id: " + jobId);
        }
        Student student = studentRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile must be created before checking eligibility"));
        ProfileCompletionResponse completion = studentService.getProfileCompletion(userId);
        List<EligibilityCriteria> activePolicies = criteriaRepository.findByActiveTrueOrderByCriteriaIdAsc();
        return evaluate(student, job, completion, activePolicies);
    }

    @Transactional(readOnly = true)
    public List<EligibilityCheckResponse> checkStudentEligibilityForAllApprovedJobs(Long userId) {
        Student student = studentRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile must be created before checking eligibility"));
        ProfileCompletionResponse completion = studentService.getProfileCompletion(userId);
        List<EligibilityCriteria> activePolicies = criteriaRepository.findByActiveTrueOrderByCriteriaIdAsc();
        return jobRepository.findAllWithCompanyByStatus(JobStatus.APPROVED)
                .stream()
                .map(job -> evaluate(student, job, completion, activePolicies))
                .toList();
    }

    /**
     * Core reusable eligibility evaluation logic invoked by both eligibility endpoints
     * and the application submission workflow.
     */
    public EligibilityCheckResponse evaluate(
            Student student,
            Job job,
            ProfileCompletionResponse completion,
            List<EligibilityCriteria> activePolicies
    ) {
        List<String> reasons = new ArrayList<>();

        if (job.getJobStatus() != JobStatus.APPROVED) {
            reasons.add("Job posting is not currently open/approved");
        }
        if (job.getApplicationDeadline().isBefore(LocalDateTime.now())) {
            reasons.add("Application deadline has passed");
        }

        // Check active TPO global policies applicable to this student
        for (EligibilityCriteria policy : activePolicies) {
            if (policy.getGraduationYear() != null
                    && student.getGraduationYear() != null
                    && !policy.getGraduationYear().equals(student.getGraduationYear())) {
                continue;
            }
            if (Boolean.TRUE.equals(policy.getRequireCompleteProfile())
                    && completion.getCompletionPercentage() < policy.getMinimumProfileCompletion()) {
                reasons.add("Policy '" + policy.getCriteriaName() + "': profile completion must be at least "
                        + policy.getMinimumProfileCompletion() + "% (current: " + completion.getCompletionPercentage() + "%)");
            }
            checkAcademicRules(
                    student,
                    policy.getMinimumCgpa(),
                    policy.getMaximumBacklogs(),
                    policy.getEligibleBranches(),
                    policy.getGraduationYear(),
                    "Policy '" + policy.getCriteriaName() + "': ",
                    reasons
            );
        }

        // If no global policies exist, still require complete profile so academic checks are valid
        if (activePolicies.isEmpty() && completion.getCompletionPercentage() < 100) {
            reasons.add("Student profile must be complete before applying (missing: "
                    + String.join(", ", completion.getMissingFields()) + ")");
        }

        // Check job-specific eligibility requirements
        checkAcademicRules(
                student,
                job.getMinimumCgpa(),
                job.getMaximumBacklogs(),
                job.getEligibleBranches(),
                job.getGraduationYear(),
                "",
                reasons
        );

        return EligibilityCheckResponse.builder()
                .jobId(job.getJobId())
                .jobTitle(job.getJobTitle())
                .companyName(job.getCompany().getCompanyName())
                .eligible(reasons.isEmpty())
                .profileCompletionPercentage(completion.getCompletionPercentage())
                .missingFields(completion.getMissingFields())
                .reasons(reasons)
                .build();
    }

    private void checkAcademicRules(
            Student student,
            BigDecimal minCgpa,
            Integer maxBacklogs,
            String eligibleBranches,
            Integer graduationYear,
            String prefix,
            List<String> reasons
    ) {
        if (minCgpa != null && minCgpa.compareTo(BigDecimal.ZERO) > 0) {
            if (student.getCgpa() == null) {
                reasons.add(prefix + "CGPA is missing from student profile");
            } else if (student.getCgpa().compareTo(minCgpa) < 0) {
                reasons.add(prefix + "CGPA " + student.getCgpa() + " is below minimum required " + minCgpa);
            }
        }

        if (maxBacklogs != null) {
            if (student.getActiveBacklogs() == null) {
                reasons.add(prefix + "Active backlogs count is missing from student profile");
            } else if (student.getActiveBacklogs() > maxBacklogs) {
                reasons.add(prefix + "Active backlogs (" + student.getActiveBacklogs()
                        + ") exceed maximum allowed (" + maxBacklogs + ")");
            }
        }

        if (eligibleBranches != null && !eligibleBranches.trim().equalsIgnoreCase("ALL")) {
            if (student.getBranch() == null || student.getBranch().isBlank()) {
                reasons.add(prefix + "Branch is missing from student profile");
            } else {
                boolean branchMatches = Arrays.stream(eligibleBranches.split(","))
                        .map(String::trim)
                        .anyMatch(b -> b.equalsIgnoreCase(student.getBranch().trim()));
                if (!branchMatches) {
                    reasons.add(prefix + "Branch '" + student.getBranch()
                            + "' is not in eligible branches: " + eligibleBranches);
                }
            }
        }

        if (graduationYear != null) {
            if (student.getGraduationYear() == null) {
                reasons.add(prefix + "Graduation year is missing from student profile");
            } else if (!student.getGraduationYear().equals(graduationYear)) {
                reasons.add(prefix + "Graduation year " + student.getGraduationYear()
                        + " does not match required year " + graduationYear);
            }
        }
    }

    private EligibilityCriteriaResponse toCriteriaResponse(EligibilityCriteria c) {
        return EligibilityCriteriaResponse.builder()
                .criteriaId(c.getCriteriaId())
                .criteriaName(c.getCriteriaName())
                .minimumCgpa(c.getMinimumCgpa())
                .maximumBacklogs(c.getMaximumBacklogs())
                .eligibleBranches(c.getEligibleBranches())
                .graduationYear(c.getGraduationYear())
                .requireCompleteProfile(c.getRequireCompleteProfile())
                .minimumProfileCompletion(c.getMinimumProfileCompletion())
                .active(c.getActive())
                .description(c.getDescription())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }
}
