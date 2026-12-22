package com.placement.campus_placement_system.eligibility.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * TPO-configured global placement eligibility policy evaluated alongside job-specific criteria.
 */
@Entity
@Table(
        name = "eligibility_criteria",
        uniqueConstraints = @UniqueConstraint(name = "uk_eligibility_criteria_name", columnNames = "criteria_name")
)
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EligibilityCriteria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "criteria_id")
    private Long criteriaId;

    @Column(name = "criteria_name", nullable = false, length = 150)
    private String criteriaName;

    @Builder.Default
    @Column(name = "minimum_cgpa", nullable = false, precision = 4, scale = 2)
    private BigDecimal minimumCgpa = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "maximum_backlogs", nullable = false)
    private Integer maximumBacklogs = 0;

    @Builder.Default
    @Column(name = "eligible_branches", nullable = false, length = 500)
    private String eligibleBranches = "ALL";

    @Column(name = "graduation_year")
    private Integer graduationYear;

    @Builder.Default
    @Column(name = "require_complete_profile", nullable = false)
    private Boolean requireCompleteProfile = Boolean.TRUE;

    @Builder.Default
    @Column(name = "minimum_profile_completion", nullable = false)
    private Integer minimumProfileCompletion = 100;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = Boolean.TRUE;

    @Column(name = "description", length = 500)
    private String description;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EligibilityCriteria other)) return false;
        return criteriaId != null && Objects.equals(criteriaId, other.criteriaId);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
