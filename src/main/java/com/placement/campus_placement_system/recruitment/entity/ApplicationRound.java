package com.placement.campus_placement_system.recruitment.entity;

import com.placement.campus_placement_system.application.entity.Application;
import com.placement.campus_placement_system.recruitment.enums.RoundResult;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(
        name = "application_rounds",
        uniqueConstraints = @UniqueConstraint(name = "uk_app_rounds_app_round", columnNames = {"application_id", "round_id"})
)
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationRound {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "application_round_id")
    private Long applicationRoundId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", nullable = false, foreignKey = @ForeignKey(name = "fk_app_rounds_application"))
    private Application application;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "round_id", nullable = false, foreignKey = @ForeignKey(name = "fk_app_rounds_round"))
    private RecruitmentRound round;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "result", nullable = false, length = 30)
    private RoundResult result = RoundResult.PENDING;

    @Column(name = "marks", precision = 6, scale = 2)
    private BigDecimal marks;

    @Column(name = "feedback", columnDefinition = "TEXT")
    private String feedback;

    @Column(name = "evaluated_at")
    private LocalDateTime evaluatedAt;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ApplicationRound other)) return false;
        return applicationRoundId != null && Objects.equals(applicationRoundId, other.applicationRoundId);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
