package com.placement.campus_placement_system.recruitment.repository;

import com.placement.campus_placement_system.recruitment.entity.ApplicationRound;
import com.placement.campus_placement_system.recruitment.enums.RoundResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ApplicationRoundRepository extends JpaRepository<ApplicationRound, Long> {

    Optional<ApplicationRound> findByApplication_ApplicationIdAndRound_RoundId(Long applicationId, Long roundId);

    @Query("""
            SELECT ar FROM ApplicationRound ar
            JOIN FETCH ar.round r JOIN FETCH r.job j JOIN FETCH j.company
            JOIN FETCH ar.application a JOIN FETCH a.student s JOIN FETCH s.user
            WHERE a.applicationId = :applicationId
            ORDER BY r.roundOrder ASC
            """)
    List<ApplicationRound> findByApplicationIdWithDetails(@Param("applicationId") Long applicationId);

    @Query("""
            SELECT ar FROM ApplicationRound ar
            JOIN FETCH ar.round r JOIN FETCH r.job j JOIN FETCH j.company
            JOIN FETCH ar.application a JOIN FETCH a.student s JOIN FETCH s.user
            WHERE r.roundId = :roundId
            ORDER BY ar.updatedAt DESC
            """)
    List<ApplicationRound> findByRoundIdWithDetails(@Param("roundId") Long roundId);

    long countByResult(RoundResult result);
}
