package com.edupath.ai.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "feature_snapshots")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeatureSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private QuizSession quizSession;

    @Column(name = "interest_score", precision = 5, scale = 2)
    private BigDecimal interestScore;

    @Column(name = "aptitude_score", precision = 5, scale = 2)
    private BigDecimal aptitudeScore;

    @Column(name = "personality_score", precision = 5, scale = 2)
    private BigDecimal personalityScore;

    @Column(name = "academic_score", precision = 5, scale = 2)
    private BigDecimal academicScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "primary_riasec", length = 1, columnDefinition = "varchar(1)")
    private RiasecCode primaryRiasec;

    @Enumerated(EnumType.STRING)
    @Column(name = "secondary_riasec", length = 1, columnDefinition = "varchar(1)")
    private RiasecCode secondaryRiasec;

    @Column(name = "parent_pressure_flag")
    private Boolean parentPressureFlag;

    @Column(name = "rote_learner_flag")
    private Boolean roteLearnerFlag;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
