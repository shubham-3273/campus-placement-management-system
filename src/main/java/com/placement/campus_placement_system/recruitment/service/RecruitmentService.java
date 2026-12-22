package com.placement.campus_placement_system.recruitment.service;

import com.placement.campus_placement_system.application.entity.Application;
import com.placement.campus_placement_system.application.enums.ApplicationStatus;
import com.placement.campus_placement_system.application.repository.ApplicationRepository;
import com.placement.campus_placement_system.company.entity.Company;
import com.placement.campus_placement_system.company.service.CompanyService;
import com.placement.campus_placement_system.exception.BusinessRuleException;
import com.placement.campus_placement_system.exception.ResourceNotFoundException;
import com.placement.campus_placement_system.job.entity.Job;
import com.placement.campus_placement_system.job.repository.JobRepository;
import com.placement.campus_placement_system.notification.enums.NotificationType;
import com.placement.campus_placement_system.notification.event.NotificationEvent;
import com.placement.campus_placement_system.recruitment.dto.request.RecruitmentRoundRequest;
import com.placement.campus_placement_system.recruitment.dto.request.RoundResultRequest;
import com.placement.campus_placement_system.recruitment.dto.response.ApplicationRoundResponse;
import com.placement.campus_placement_system.recruitment.dto.response.RecruitmentOverviewResponse;
import com.placement.campus_placement_system.recruitment.dto.response.RecruitmentRoundResponse;
import com.placement.campus_placement_system.recruitment.entity.ApplicationRound;
import com.placement.campus_placement_system.recruitment.entity.RecruitmentRound;
import com.placement.campus_placement_system.recruitment.enums.RoundResult;
import com.placement.campus_placement_system.recruitment.enums.RoundStatus;
import com.placement.campus_placement_system.recruitment.enums.RoundType;
import com.placement.campus_placement_system.recruitment.repository.ApplicationRoundRepository;
import com.placement.campus_placement_system.recruitment.repository.RecruitmentRoundRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecruitmentService {

    private final RecruitmentRoundRepository roundRepository;
    private final ApplicationRoundRepository applicationRoundRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final CompanyService companyService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public RecruitmentRound createRoundEntity(Long recruiterUserId, Long jobId, RecruitmentRoundRequest req) {
        Job job = verifyRecruiterOwnsJob(recruiterUserId, jobId);
        RecruitmentRound round = RecruitmentRound.builder()
                .job(job)
                .roundName(req.getRoundName().trim())
                .roundType(req.getRoundType())
                .description(req.getDescription() != null ? req.getDescription().trim() : null)
                .scheduledAt(req.getScheduledAt())
                .location(req.getLocation() != null ? req.getLocation().trim() : null)
                .meetingLink(req.getMeetingLink() != null ? req.getMeetingLink().trim() : null)
                .roundOrder(req.getRoundOrder())
                .status(req.getStatus() != null ? req.getStatus() : RoundStatus.SCHEDULED)
                .build();
        RecruitmentRound saved = roundRepository.save(round);
        applicationRepository.findByJobIdAndStatus(jobId, null, Pageable.unpaged())
                .stream()
                .filter(a -> a.getApplicationStatus() != ApplicationStatus.REJECTED
                        && a.getApplicationStatus() != ApplicationStatus.DECLINED)
                .forEach(a -> eventPublisher.publishEvent(new NotificationEvent(
                        a.getStudent().getUser().getUserId(),
                        "Recruitment Round Scheduled",
                        "Round '" + saved.getRoundName() + "' for '" + job.getJobTitle()
                                + "' at " + job.getCompany().getCompanyName()
                                + " is scheduled on " + saved.getScheduledAt() + ".",
                        NotificationType.ROUND_SCHEDULED,
                        "ROUND_SCHED_" + saved.getRoundId() + "_U_" + a.getStudent().getUser().getUserId()
                )));
        log.info("Created recruitment round id={} for jobId={}", saved.getRoundId(), jobId);
        return saved;
    }

    @Transactional
    public RecruitmentRoundResponse createRound(Long recruiterUserId, Long jobId, RecruitmentRoundRequest req) {
        return toRoundResponse(createRoundEntity(recruiterUserId, jobId, req));
    }

    @Transactional(readOnly = true)
    public List<RecruitmentRoundResponse> getRoundsForJob(Long recruiterUserId, Long jobId) {
        verifyRecruiterOwnsJob(recruiterUserId, jobId);
        return roundRepository.findByJobIdOrdered(jobId).stream().map(this::toRoundResponse).toList();
    }

    @Transactional
    public RecruitmentRoundResponse updateRound(Long recruiterUserId, Long roundId, RecruitmentRoundRequest req) {
        RecruitmentRound round = findOwnedRound(recruiterUserId, roundId);
        round.setRoundName(req.getRoundName().trim());
        round.setRoundType(req.getRoundType());
        round.setDescription(req.getDescription() != null ? req.getDescription().trim() : null);
        round.setScheduledAt(req.getScheduledAt());
        round.setLocation(req.getLocation() != null ? req.getLocation().trim() : null);
        round.setMeetingLink(req.getMeetingLink() != null ? req.getMeetingLink().trim() : null);
        round.setRoundOrder(req.getRoundOrder());
        if (req.getStatus() != null) {
            round.setStatus(req.getStatus());
        }
        return toRoundResponse(roundRepository.save(round));
    }

    @Transactional
    public ApplicationRound recordResultEntity(Long recruiterUserId, Long roundId, RoundResultRequest req) {
        RecruitmentRound round = findOwnedRound(recruiterUserId, roundId);
        Application application = applicationRepository.findWithFullDetailsById(req.getApplicationId())
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + req.getApplicationId()));

        if (!application.getJob().getJobId().equals(round.getJob().getJobId())) {
            throw new BusinessRuleException("Application does not belong to the job associated with this round");
        }

        ApplicationRound appRound = applicationRoundRepository
                .findByApplication_ApplicationIdAndRound_RoundId(application.getApplicationId(), roundId)
                .orElseGet(() -> ApplicationRound.builder().application(application).round(round).build());

        appRound.setResult(req.getResult());
        appRound.setMarks(req.getMarks());
        appRound.setFeedback(req.getFeedback() != null ? req.getFeedback().trim() : null);
        appRound.setEvaluatedAt(LocalDateTime.now());
        ApplicationRound saved = applicationRoundRepository.save(appRound);
        eventPublisher.publishEvent(new NotificationEvent(
                application.getStudent().getUser().getUserId(),
                "Recruitment Round Result Published",
                "Result for '" + round.getRoundName() + "' (" + round.getJob().getJobTitle()
                        + "): " + req.getResult() + ".",
                NotificationType.ROUND_RESULT,
                "ROUND_RESULT_" + saved.getApplicationRoundId() + "_" + req.getResult()
        ));

        // Keep application lifecycle synchronized without violating allowed transitions
        syncApplicationStatus(application, round.getRoundType(), req.getResult());
        return saved;
    }

    @Transactional
    public ApplicationRoundResponse recordResult(Long recruiterUserId, Long roundId, RoundResultRequest req) {
        return toAppRoundResponse(recordResultEntity(recruiterUserId, roundId, req));
    }

    @Transactional(readOnly = true)
    public List<ApplicationRoundResponse> getResultsForRound(Long recruiterUserId, Long roundId) {
        findOwnedRound(recruiterUserId, roundId);
        return applicationRoundRepository.findByRoundIdWithDetails(roundId)
                .stream().map(this::toAppRoundResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ApplicationRoundResponse> getStudentApplicationRounds(Long studentUserId, Long applicationId) {
        Application application = applicationRepository.findWithFullDetailsById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + applicationId));
        if (!application.getStudent().getUser().getUserId().equals(studentUserId)) {
            throw new AccessDeniedException("You can only view rounds for your own applications");
        }
        return applicationRoundRepository.findByApplicationIdWithDetails(applicationId)
                .stream().map(this::toAppRoundResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<RecruitmentRoundResponse> getStudentSchedule(Long studentUserId) {
        return roundRepository.findUpcomingForStudent(studentUserId)
                .stream().map(this::toRoundResponse).toList();
    }

    @Transactional(readOnly = true)
    public RecruitmentOverviewResponse getTpoOverview() {
        List<RecruitmentRoundResponse> rounds = roundRepository.findAllWithDetails()
                .stream().map(this::toRoundResponse).toList();
        return RecruitmentOverviewResponse.builder()
                .totalRounds(roundRepository.count())
                .scheduledRounds(roundRepository.countByStatus(RoundStatus.SCHEDULED))
                .inProgressRounds(roundRepository.countByStatus(RoundStatus.IN_PROGRESS))
                .completedRounds(roundRepository.countByStatus(RoundStatus.COMPLETED))
                .totalEvaluations(applicationRoundRepository.count())
                .passedCount(applicationRoundRepository.countByResult(RoundResult.PASSED))
                .failedCount(applicationRoundRepository.countByResult(RoundResult.FAILED))
                .shortlistedCount(applicationRoundRepository.countByResult(RoundResult.SHORTLISTED))
                .rounds(rounds)
                .build();
    }

    private void syncApplicationStatus(Application app, RoundType type, RoundResult result) {
        ApplicationStatus current = app.getApplicationStatus();
        ApplicationStatus desired = switch (result) {
            case FAILED, ABSENT -> ApplicationStatus.REJECTED;
            case SHORTLISTED -> ApplicationStatus.SHORTLISTED;
            case PASSED -> type == RoundType.ONLINE_ASSESSMENT ? ApplicationStatus.ASSESSMENT
                    : (type == RoundType.HR_INTERVIEW ? ApplicationStatus.SELECTED : ApplicationStatus.INTERVIEW);
            case PENDING -> current;
        };
        if (desired != current && current.canTransitionTo(desired)) {
            app.setApplicationStatus(desired);
            applicationRepository.save(app);
        }
    }

    private Job verifyRecruiterOwnsJob(Long recruiterUserId, Long jobId) {
        Company company = companyService.getCompanyEntityForRecruiter(recruiterUserId);
        Job job = jobRepository.findWithCompanyById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + jobId));
        if (!job.getCompany().getCompanyId().equals(company.getCompanyId())) {
            throw new AccessDeniedException("You do not have permission to manage rounds for this job");
        }
        return job;
    }

    private RecruitmentRound findOwnedRound(Long recruiterUserId, Long roundId) {
        Company company = companyService.getCompanyEntityForRecruiter(recruiterUserId);
        RecruitmentRound round = roundRepository.findWithJobAndCompanyById(roundId)
                .orElseThrow(() -> new ResourceNotFoundException("Recruitment round not found with id: " + roundId));
        if (!round.getJob().getCompany().getCompanyId().equals(company.getCompanyId())) {
            throw new AccessDeniedException("You do not have permission to manage this recruitment round");
        }
        return round;
    }

    private RecruitmentRoundResponse toRoundResponse(RecruitmentRound r) {
        return RecruitmentRoundResponse.builder()
                .roundId(r.getRoundId())
                .jobId(r.getJob().getJobId())
                .jobTitle(r.getJob().getJobTitle())
                .companyName(r.getJob().getCompany().getCompanyName())
                .roundName(r.getRoundName())
                .roundType(r.getRoundType())
                .description(r.getDescription())
                .scheduledAt(r.getScheduledAt())
                .location(r.getLocation())
                .meetingLink(r.getMeetingLink())
                .roundOrder(r.getRoundOrder())
                .status(r.getStatus())
                .createdAt(r.getCreatedAt())
                .updatedAt(r.getUpdatedAt())
                .build();
    }

    private ApplicationRoundResponse toAppRoundResponse(ApplicationRound ar) {
        return ApplicationRoundResponse.builder()
                .applicationRoundId(ar.getApplicationRoundId())
                .applicationId(ar.getApplication().getApplicationId())
                .studentName(ar.getApplication().getStudent().getUser().getName())
                .rollNumber(ar.getApplication().getStudent().getRollNumber())
                .roundId(ar.getRound().getRoundId())
                .roundName(ar.getRound().getRoundName())
                .roundType(ar.getRound().getRoundType())
                .roundOrder(ar.getRound().getRoundOrder())
                .scheduledAt(ar.getRound().getScheduledAt())
                .location(ar.getRound().getLocation())
                .meetingLink(ar.getRound().getMeetingLink())
                .result(ar.getResult())
                .marks(ar.getMarks())
                .feedback(ar.getFeedback())
                .evaluatedAt(ar.getEvaluatedAt())
                .build();
    }
}
