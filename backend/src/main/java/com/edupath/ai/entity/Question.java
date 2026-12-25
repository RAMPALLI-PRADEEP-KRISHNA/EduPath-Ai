package com.edupath.ai.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "questions",
        indexes = {
                @Index(name = "idx_questions_question_order", columnList = "question_order"),
                @Index(name = "idx_questions_active", columnList = "active"),
                @Index(name = "idx_questions_category", columnList = "category"),
                @Index(name = "idx_questions_active_category_order", columnList = "active, category, question_order"),
                @Index(name = "idx_questions_question_id_code", columnList = "question_id_code")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true, exclude = {"optionsJson", "answers"})
public class Question extends BaseEntity {

    /**
     * Human-readable bank ID from v3 (e.g. "APT-01", "INT-05", "PER-03").
     * Unique per active question; used for traceability.
     */
    @Size(max = 20)
    @Column(name = "question_id_code", length = 20)
    private String questionIdCode;

    @NotBlank
    @Column(name = "question_text", nullable = false, columnDefinition = "TEXT")
    private String questionText;

    @NotNull
    @Column(name = "question_order", nullable = false)
    private Integer questionOrder;

    /**
     * MCQ_SINGLE  — aptitude; has a correct answer and timing.
     * SCENARIO_CHOICE — interest / personality / CVP / situational / parent-pressure.
     * SINGLE_CHOICE — legacy (old bank); kept for backwards compatibility.
     */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "question_type", nullable = false, length = 30)
    @Builder.Default
    private QuestionType questionType = QuestionType.SCENARIO_CHOICE;

    /**
     * v3 category: APTITUDE, INTEREST, PERSONALITY_RIASEC,
     * COMFORT_VS_PERFORMANCE, SITUATIONAL, PARENT_PRESSURE.
     */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 30)
    @Builder.Default
    private QuestionCategory category = QuestionCategory.INTEREST;

    /**
     * For PERSONALITY_RIASEC questions that map to a single RIASEC dimension
     * at the question level. Nullable — Interest and other categories set
     * RIASEC per-option in optionsJson instead.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "riasec_code", length = 1)
    private RiasecCode riasecCode;

    /**
     * Index (0-based) of the correct option. Only populated for APTITUDE (MCQ_SINGLE).
     * NULL for scenario-choice categories where no single answer is "correct".
     */
    @Column(name = "correct_option_index")
    private Integer correctOptionIndex;

    /**
     * Whether this question uses the response-time tracking mechanism.
     * TRUE for all APTITUDE questions; FALSE for all others.
     */
    @NotNull
    @Column(name = "timing_enabled", nullable = false)
    @Builder.Default
    private Boolean timingEnabled = false;

    /**
     * Expected time in seconds from v3 bank (e.g. 20s for MEDIUM aptitude).
     * Used to compute aptitude score bands. NULL for non-aptitude questions.
     */
    @Column(name = "expected_reasoning_seconds")
    private Integer expectedReasoningSeconds;

    /**
     * Aptitude sub-domain (e.g. "Numerical Reasoning", "Logical Reasoning").
     * NULL for non-aptitude questions.
     */
    @Size(max = 100)
    @Column(name = "aptitude_domain", length = 100)
    private String aptitudeDomain;

    /**
     * Difficulty level for APTITUDE questions. NULL for non-aptitude.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty", length = 20)
    private QuestionDifficulty difficulty;

    /**
     * JSON array of option objects.
     *
     * For MCQ_SINGLE (Aptitude):
     *   [{optionIndex, optionText}, ...]
     *
     * For SCENARIO_CHOICE (Interest / Personality / CVP / Situational / Parent Pressure):
     *   [{optionIndex, optionText, primaryInterestDomain, secondaryInterestDomain,
     *     primaryRiasecDimension, evidenceLevel, scoringReason, ...}, ...]
     *
     * Full v3 option metadata is stored here so the scoring engine can read it at runtime.
     */
    @NotBlank
    @Column(name = "options_json", nullable = false, columnDefinition = "TEXT")
    private String optionsJson;

    @Column(name = "metadata_json", columnDefinition = "TEXT")
    private String metadataJson;

    @NotNull
    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    @OneToMany(mappedBy = "question", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Answer> answers = new ArrayList<>();
}
