package com.edupath.ai.repository;

import com.edupath.ai.entity.Question;
import com.edupath.ai.entity.QuestionCategory;
import com.edupath.ai.entity.RiasecCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {

    /** All active questions in question_order — used for full list fetches. */
    List<Question> findByActiveTrueOrderByQuestionOrderAsc();

    /** All active questions in a given category, ordered — used by the adaptive engine. */
    List<Question> findByActiveTrueAndCategoryOrderByQuestionOrderAsc(QuestionCategory category);

    /** All active questions NOT yet answered, ordered — fallback for next question. */
    List<Question> findByActiveTrueAndIdNotInOrderByQuestionOrderAsc(List<Long> answeredIds);

    /**
     * Pick the next unanswered question in a specific category.
     * This is the primary method used by AdaptiveQuizServiceImpl for v3.
     */
    Optional<Question> findFirstByActiveTrueAndCategoryAndIdNotInOrderByQuestionOrderAsc(
            QuestionCategory category,
            List<Long> answeredIds
    );

    /** Count of active questions in a category — used to know if a category is exhausted. */
    long countByActiveTrueAndCategory(QuestionCategory category);

    // ── Legacy RIASEC-code-based queries (kept for backwards compatibility) ──

    List<Question> findByActiveTrueAndRiasecCodeOrderByQuestionOrderAsc(RiasecCode riasecCode);

    Optional<Question> findFirstByActiveTrueAndRiasecCodeAndIdNotInOrderByQuestionOrderAsc(
            RiasecCode riasecCode,
            List<Long> answeredIds
    );
}
