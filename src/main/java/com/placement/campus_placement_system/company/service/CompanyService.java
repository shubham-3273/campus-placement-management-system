package com.placement.campus_placement_system.company.service;

import com.placement.campus_placement_system.auth.entity.User;
import com.placement.campus_placement_system.auth.enums.Role;
import com.placement.campus_placement_system.auth.repository.UserRepository;
import com.placement.campus_placement_system.company.dto.request.CompanyRequest;
import com.placement.campus_placement_system.company.dto.request.CreateRecruiterRequest;
import com.placement.campus_placement_system.company.dto.response.CompanyResponse;
import com.placement.campus_placement_system.company.dto.response.RecruiterCompanyResponse;
import com.placement.campus_placement_system.company.entity.Company;
import com.placement.campus_placement_system.company.entity.RecruiterCompany;
import com.placement.campus_placement_system.company.enums.CompanyStatus;
import com.placement.campus_placement_system.company.repository.CompanyRepository;
import com.placement.campus_placement_system.company.repository.RecruiterCompanyRepository;
import com.placement.campus_placement_system.exception.ConflictException;
import com.placement.campus_placement_system.exception.DuplicateEmailException;
import com.placement.campus_placement_system.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/**
 * Business logic for TPO company management and recruiter-company associations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final RecruiterCompanyRepository recruiterCompanyRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public CompanyResponse createCompany(CompanyRequest request) {
        String normalizedName = request.getCompanyName().trim();
        if (companyRepository.existsByCompanyNameIgnoreCase(normalizedName)) {
            throw new ConflictException("A company with this name already exists");
        }

        Company company = Company.builder()
                .companyName(normalizedName)
                .industry(request.getIndustry().trim())
                .description(trimToNull(request.getDescription()))
                .website(trimToNull(request.getWebsite()))
                .location(trimToNull(request.getLocation()))
                .companyEmail(request.getCompanyEmail().trim().toLowerCase(Locale.ROOT))
                .contactNumber(trimToNull(request.getContactNumber()))
                .status(CompanyStatus.PENDING)
                .build();

        Company saved = companyRepository.save(company);
        log.info("Created company id={} name={}", saved.getCompanyId(), saved.getCompanyName());
        return toCompanyResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<CompanyResponse> getAllCompanies(CompanyStatus status, String search, Pageable pageable) {
        String cleanSearch = trimToNull(search);
        return companyRepository.searchCompanies(status, cleanSearch, pageable)
                .map(this::toCompanyResponse);
    }

    @Transactional(readOnly = true)
    public CompanyResponse getCompanyById(Long companyId) {
        Company company = findCompanyOrThrow(companyId);
        return toCompanyResponse(company);
    }

    @Transactional
    public CompanyResponse updateCompany(Long companyId, CompanyRequest request) {
        Company company = findCompanyOrThrow(companyId);
        applyUpdates(company, request);
        Company saved = companyRepository.save(company);
        log.info("Updated company id={}", saved.getCompanyId());
        return toCompanyResponse(saved);
    }

    @Transactional
    public CompanyResponse updateCompanyStatus(Long companyId, CompanyStatus newStatus) {
        Company company = findCompanyOrThrow(companyId);
        company.setStatus(newStatus);
        Company saved = companyRepository.save(company);
        log.info("Updated company id={} status to {}", saved.getCompanyId(), newStatus);
        return toCompanyResponse(saved);
    }

    @Transactional
    public RecruiterCompanyResponse createRecruiterForCompany(Long companyId, CreateRecruiterRequest request) {
        Company company = findCompanyOrThrow(companyId);
        String normalizedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateEmailException("An account with this email already exists");
        }

        User recruiterUser = User.builder()
                .name(request.getName().trim())
                .email(normalizedEmail)
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.RECRUITER)
                .active(Boolean.TRUE)
                .build();
        User savedUser = userRepository.save(recruiterUser);

        RecruiterCompany association = RecruiterCompany.builder()
                .user(savedUser)
                .company(company)
                .designation(trimToNull(request.getDesignation()))
                .build();
        RecruiterCompany savedAssociation = recruiterCompanyRepository.save(association);

        log.info("Onboarded recruiter userId={} for companyId={}", savedUser.getUserId(), companyId);
        return toRecruiterResponse(savedAssociation);
    }

    @Transactional(readOnly = true)
    public List<RecruiterCompanyResponse> getRecruitersByCompany(Long companyId) {
        findCompanyOrThrow(companyId);
        return recruiterCompanyRepository.findAllWithDetailsByCompanyId(companyId)
                .stream()
                .map(this::toRecruiterResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CompanyResponse getRecruiterCompany(Long recruiterUserId) {
        RecruiterCompany association = recruiterCompanyRepository.findWithDetailsByUserId(recruiterUserId)
                .orElseThrow(() -> new ResourceNotFoundException("No company is associated with this recruiter account"));
        return toCompanyResponse(association.getCompany());
    }

    @Transactional
    public CompanyResponse updateRecruiterCompany(Long recruiterUserId, CompanyRequest request) {
        RecruiterCompany association = recruiterCompanyRepository.findWithDetailsByUserId(recruiterUserId)
                .orElseThrow(() -> new ResourceNotFoundException("No company is associated with this recruiter account"));

        Company company = association.getCompany();
        applyUpdates(company, request);
        // Note: status cannot be modified by recruiter
        Company saved = companyRepository.save(company);
        log.info("Recruiter userId={} updated company id={}", recruiterUserId, saved.getCompanyId());
        return toCompanyResponse(saved);
    }

    @Transactional(readOnly = true)
    public Company getCompanyEntityForRecruiter(Long recruiterUserId) {
        return recruiterCompanyRepository.findWithDetailsByUserId(recruiterUserId)
                .orElseThrow(() -> new ResourceNotFoundException("No company is associated with this recruiter account"))
                .getCompany();
    }

    @Transactional(readOnly = true)
    public Company findCompanyOrThrow(Long companyId) {
        return companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + companyId));
    }

    private void applyUpdates(Company company, CompanyRequest request) {
        String normalizedName = request.getCompanyName().trim();
        if (!normalizedName.equalsIgnoreCase(company.getCompanyName())
                && companyRepository.existsByCompanyNameIgnoreCaseAndCompanyIdNot(normalizedName, company.getCompanyId())) {
            throw new ConflictException("A company with this name already exists");
        }
        company.setCompanyName(normalizedName);
        company.setIndustry(request.getIndustry().trim());
        company.setDescription(trimToNull(request.getDescription()));
        company.setWebsite(trimToNull(request.getWebsite()));
        company.setLocation(trimToNull(request.getLocation()));
        company.setCompanyEmail(request.getCompanyEmail().trim().toLowerCase(Locale.ROOT));
        company.setContactNumber(trimToNull(request.getContactNumber()));
    }

    public CompanyResponse toCompanyResponse(Company company) {
        return CompanyResponse.builder()
                .companyId(company.getCompanyId())
                .companyName(company.getCompanyName())
                .industry(company.getIndustry())
                .description(company.getDescription())
                .website(company.getWebsite())
                .location(company.getLocation())
                .companyEmail(company.getCompanyEmail())
                .contactNumber(company.getContactNumber())
                .status(company.getStatus())
                .createdAt(company.getCreatedAt())
                .updatedAt(company.getUpdatedAt())
                .build();
    }

    private RecruiterCompanyResponse toRecruiterResponse(RecruiterCompany rc) {
        return RecruiterCompanyResponse.builder()
                .recruiterCompanyId(rc.getRecruiterCompanyId())
                .userId(rc.getUser().getUserId())
                .recruiterName(rc.getUser().getName())
                .recruiterEmail(rc.getUser().getEmail())
                .companyId(rc.getCompany().getCompanyId())
                .companyName(rc.getCompany().getCompanyName())
                .designation(rc.getDesignation())
                .createdAt(rc.getCreatedAt())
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
