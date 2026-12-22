package com.placement.campus_placement_system.company.repository;

import com.placement.campus_placement_system.company.entity.Company;
import com.placement.campus_placement_system.company.enums.CompanyStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CompanyRepository extends JpaRepository<Company, Long> {

    Optional<Company> findByCompanyNameIgnoreCase(String companyName);

    boolean existsByCompanyNameIgnoreCase(String companyName);

    boolean existsByCompanyNameIgnoreCaseAndCompanyIdNot(String companyName, Long companyId);

    long countByStatus(CompanyStatus status);

    List<Company> findByStatusOrderByCompanyNameAsc(CompanyStatus status);

    @Query("""
            SELECT c FROM Company c
            WHERE (:status IS NULL OR c.status = :status)
              AND (:search IS NULL OR LOWER(c.companyName) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))
                   OR LOWER(c.industry) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))
                   OR LOWER(COALESCE(c.location, '')) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
            """)
    Page<Company> searchCompanies(
            @Param("status") CompanyStatus status,
            @Param("search") String search,
            Pageable pageable
    );
}
