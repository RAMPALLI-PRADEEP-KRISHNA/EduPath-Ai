package com.edupath.ai.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "answers",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_answer_session_question",
                columnNames = {"quiz_session_id", "question_id"}
        ),
        indexes = {
                @Index(name = "idx_answers_quiz_session_id", columnList = "quiz_session_id"),
                @Index(name = "idx_answers_question_id", columnList = "question_id")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true, exclude = {"quizSession", "question"})
public class Answer extends BaseEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "quiz_session_id", nullable = false)
    private QuizSession quizSession;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @NotNull
    @Column(name = "selected_option_index", nullable = false)
    private Integer selectedOptionIndex;

    /**
     * Time taken by the student to answer, in milliseconds.
     * Tracked via performance.now() in the frontend for APTITUDE questions.
     * NULL for non-timed categories.
     */
    @Column(name = "response_time_ms")
    private Long responseTimeMs;

    /**
     * Whether the student selected the correct option.
     * TRUE/FALSE only for APTITUDE (MCQ_SINGLE) questions where a correctOptionIndex exists.
     * NULL for all scenario-choice categories.
     */
    @Column(name = "is_correct")
    private Boolean isCorrect;

    @NotNull
    @Column(name = "answered_at", nullable = false)
    private LocalDateTime answeredAt;
}
