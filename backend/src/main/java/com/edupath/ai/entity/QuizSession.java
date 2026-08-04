package com.edupath.ai.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "quiz_sessions",
        indexes = {
                @Index(name = "idx_quiz_sessions_student_id", columnList = "student_id"),
                @Index(name = "idx_quiz_sessions_status", columnList = "status"),
                @Index(name = "idx_quiz_sessions_student_status", columnList = "student_id, status"),
                @Index(name = "idx_quiz_sessions_started_at", columnList = "started_at")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true, exclude = {"student", "answers", "recommendations"})
public class QuizSession extends BaseEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private QuizSessionStatus status = QuizSessionStatus.IN_PROGRESS;

    @NotNull
    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "scored_at")
    private LocalDateTime scoredAt;

    @Column(name = "score_r", precision = 5, scale = 2)
    private BigDecimal scoreR;

    @Column(name = "score_i", precision = 5, scale = 2)
    private BigDecimal scoreI;

    @Column(name = "score_a", precision = 5, scale = 2)
    private BigDecimal scoreA;

    @Column(name = "score_s", precision = 5, scale = 2)
    private BigDecimal scoreS;

    @Column(name = "score_e", precision = 5, scale = 2)
    private BigDecimal scoreE;

    @Column(name = "score_c", precision = 5, scale = 2)
    private BigDecimal scoreC;

    @Enumerated(EnumType.STRING)
    @Column(name = "primary_code", length = 1)
    private RiasecCode primaryCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "secondary_code", length = 1)
    private RiasecCode secondaryCode;

    @Column(name = "interest_score", precision = 5, scale = 2)
    private BigDecimal interestScore;

    @Column(name = "aptitude_score", precision = 5, scale = 2)
    private BigDecimal aptitudeScore;

    @Column(name = "personality_score", precision = 5, scale = 2)
    private BigDecimal personalityScore;

    @Column(name = "academic_score", precision = 5, scale = 2)
    private BigDecimal academicScore;

    @Column(name = "rote_learning_flag")
    private Boolean roteLearningFlag;

    @Column(name = "inconsistent_flag")
    private Boolean inconsistentFlag;

    @Enumerated(EnumType.STRING)
    @Column(name = "career_clarity", length = 20)
    private CareerClarity careerClarity;

    @Enumerated(EnumType.STRING)
    @Column(name = "parent_pressure_classification", length = 30)
    private ParentPressureClassification parentPressureClassification;

    @OneToMany(
            mappedBy = "quizSession",
            fetch = FetchType.LAZY,
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @Builder.Default
    private List<Answer> answers = new ArrayList<>();

    @OneToMany(
            mappedBy = "quizSession",
            fetch = FetchType.LAZY,
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @Builder.Default
    private List<Recommendation> recommendations = new ArrayList<>();
}
