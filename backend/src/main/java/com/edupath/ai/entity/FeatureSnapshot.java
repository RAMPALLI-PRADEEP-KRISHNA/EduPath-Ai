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

    @Column(name = "assessment_version", length = 50)
    private String assessmentVersion;

    @Column(name = "scoring_version", length = 50)
    private String scoringVersion;

    @Column(name = "aptitude_domains_json", columnDefinition = "TEXT")
    private String aptitudeDomainsJson;

    @Column(name = "interest_profile_json", columnDefinition = "TEXT")
    private String interestProfileJson;

    @Column(name = "riasec_profile_json", columnDefinition = "TEXT")
    private String riasecProfileJson;

    @Column(name = "study_profile_json", columnDefinition = "TEXT")
    private String studyProfileJson;

    @Column(name = "situational_profile_json", columnDefinition = "TEXT")
    private String situationalProfileJson;

    @Column(name = "mental_readiness_json", columnDefinition = "TEXT")
    private String mentalReadinessJson;

    @Column(name = "external_influence_json", columnDefinition = "TEXT")
    private String externalInfluenceJson;

    @Column(name = "diagnostic_metrics_json", columnDefinition = "TEXT")
    private String diagnosticMetricsJson;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
