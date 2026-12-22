package com.placement.campus_placement_system.eligibility.repository;

import com.placement.campus_placement_system.eligibility.entity.EligibilityCriteria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EligibilityCriteriaRepository extends JpaRepository<EligibilityCriteria, Long> {

    List<EligibilityCriteria> findByActiveTrueOrderByCriteriaIdAsc();

    boolean existsByCriteriaNameIgnoreCase(String criteriaName);

    boolean existsByCriteriaNameIgnoreCaseAndCriteriaIdNot(String criteriaName, Long criteriaId);
}
