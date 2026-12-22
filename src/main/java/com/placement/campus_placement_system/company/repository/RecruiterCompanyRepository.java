package com.placement.campus_placement_system.company.repository;

import com.placement.campus_placement_system.company.entity.RecruiterCompany;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RecruiterCompanyRepository extends JpaRepository<RecruiterCompany, Long> {

    @Query("SELECT rc FROM RecruiterCompany rc JOIN FETCH rc.company JOIN FETCH rc.user WHERE rc.user.userId = :userId")
    Optional<RecruiterCompany> findWithDetailsByUserId(@Param("userId") Long userId);

    @Query("SELECT rc FROM RecruiterCompany rc JOIN FETCH rc.user JOIN FETCH rc.company WHERE rc.company.companyId = :companyId ORDER BY rc.createdAt DESC")
    List<RecruiterCompany> findAllWithDetailsByCompanyId(@Param("companyId") Long companyId);

    boolean existsByUser_UserId(Long userId);
}
