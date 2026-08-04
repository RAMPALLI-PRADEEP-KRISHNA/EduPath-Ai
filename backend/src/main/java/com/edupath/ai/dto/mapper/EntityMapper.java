package com.edupath.ai.dto.mapper;

import com.edupath.ai.dto.answer.AnswerResponse;
import com.edupath.ai.dto.question.QuestionOptionDto;
import com.edupath.ai.dto.question.QuestionResponse;
import com.edupath.ai.dto.quiz.QuizSessionResponse;
import com.edupath.ai.dto.recommendation.RecommendationResponse;
import com.edupath.ai.dto.student.StudentResponse;
import com.edupath.ai.entity.Answer;
import com.edupath.ai.entity.Question;
import com.edupath.ai.entity.QuizSession;
import com.edupath.ai.entity.Recommendation;
import com.edupath.ai.entity.Student;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.experimental.UtilityClass;

import java.util.Collections;
import java.util.List;

@UtilityClass
public class EntityMapper {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    public StudentResponse toStudentResponse(Student student) {
        if (student == null) {
            return null;
        }
        return StudentResponse.builder()
                .id(student.getId())
                .email(student.getEmail())
                .fullName(student.getFullName())
                .dateOfBirth(student.getDateOfBirth())
                .gender(student.getGender())
                .currentClass(student.getCurrentClass())
                .board(student.getBoard())
                .state(student.getState())
                .city(student.getCity())
                .schoolName(student.getSchoolName())
                .interests(student.getInterests())
                .mathMarks(student.getMathMarks())
                .scienceMarks(student.getScienceMarks())
                .englishMarks(student.getEnglishMarks())
                .preferredLanguage(student.getPreferredLanguage())
                .enabled(student.getEnabled())
                .createdAt(student.getCreatedAt())
                .updatedAt(student.getUpdatedAt())
                .build();
    }

    public QuestionResponse toQuestionResponse(Question question) {
        if (question == null) {
            return null;
        }
        return QuestionResponse.builder()
                .id(question.getId())
                .questionIdCode(question.getQuestionIdCode())
                .questionText(question.getQuestionText())
                .questionOrder(question.getQuestionOrder())
                .questionType(question.getQuestionType())
                .category(question.getCategory())
                .riasecCode(question.getRiasecCode())
                .timingEnabled(question.getTimingEnabled())
                .expectedReasoningSeconds(question.getExpectedReasoningSeconds())
                .difficulty(question.getDifficulty())
                .aptitudeDomain(question.getAptitudeDomain())
                .options(parseOptionsForClient(question.getOptionsJson()))
                .build();
    }

    public QuizSessionResponse toQuizSessionResponse(QuizSession quizSession, Long answeredCount) {
        if (quizSession == null) {
            return null;
        }
        return QuizSessionResponse.builder()
                .id(quizSession.getId())
                .studentId(quizSession.getStudent() != null ? quizSession.getStudent().getId() : null)
                .status(quizSession.getStatus())
                .startedAt(quizSession.getStartedAt())
                .submittedAt(quizSession.getSubmittedAt())
                .scoredAt(quizSession.getScoredAt())
                .scoreR(quizSession.getScoreR())
                .scoreI(quizSession.getScoreI())
                .scoreA(quizSession.getScoreA())
                .scoreS(quizSession.getScoreS())
                .scoreE(quizSession.getScoreE())
                .scoreC(quizSession.getScoreC())
                .primaryCode(quizSession.getPrimaryCode())
                .secondaryCode(quizSession.getSecondaryCode())
                .interestScore(quizSession.getInterestScore())
                .aptitudeScore(quizSession.getAptitudeScore())
                .personalityScore(quizSession.getPersonalityScore())
                .academicScore(quizSession.getAcademicScore())
                .roteLearningFlag(quizSession.getRoteLearningFlag())
                .inconsistentFlag(quizSession.getInconsistentFlag())
                .careerClarity(quizSession.getCareerClarity())
                .parentPressureClassification(quizSession.getParentPressureClassification())
                .answeredCount(answeredCount)
                .build();
    }

    public AnswerResponse toAnswerResponse(Answer answer) {
        if (answer == null) {
            return null;
        }
        return AnswerResponse.builder()
                .id(answer.getId())
                .quizSessionId(answer.getQuizSession() != null ? answer.getQuizSession().getId() : null)
                .questionId(answer.getQuestion() != null ? answer.getQuestion().getId() : null)
                .selectedOptionIndex(answer.getSelectedOptionIndex())
                .responseTimeMs(answer.getResponseTimeMs())
                .isCorrect(answer.getIsCorrect())
                .answeredAt(answer.getAnsweredAt())
                .build();
    }

    public RecommendationResponse toRecommendationResponse(Recommendation recommendation) {
        if (recommendation == null) {
            return null;
        }
        return RecommendationResponse.builder()
                .id(recommendation.getId())
                .studentId(recommendation.getStudent() != null ? recommendation.getStudent().getId() : null)
                .quizSessionId(recommendation.getQuizSession() != null ? recommendation.getQuizSession().getId() : null)
                .recommendationType(recommendation.getRecommendationType())
                .title(recommendation.getTitle())
                .code(recommendation.getCode())
                .rankOrder(recommendation.getRankOrder())
                .matchScore(recommendation.getMatchScore())
                .rationale(recommendation.getRationale())
                .confidenceScore(recommendation.getConfidenceScore())
                .explanation(recommendation.getExplanation())
                .supportingFactors(recommendation.getSupportingFactors())
                .ruleVersionId(recommendation.getRuleVersion() != null ? recommendation.getRuleVersion().getId() : null)
                .createdAt(recommendation.getCreatedAt())
                .build();
    }

    public List<QuestionResponse> toQuestionResponseList(List<Question> questions) {
        if (questions == null) {
            return Collections.emptyList();
        }
        return questions.stream()
                .map(EntityMapper::toQuestionResponse)
                .toList();
    }

    public List<RecommendationResponse> toRecommendationResponseList(List<Recommendation> recommendations) {
        if (recommendations == null) {
            return Collections.emptyList();
        }
        return recommendations.stream()
                .map(EntityMapper::toRecommendationResponse)
                .toList();
    }

    /**
     * Parses the options JSON and strips all per-option metadata before sending to the client.
     * The client receives only optionIndex + optionText.
     * The full v3 metadata (primaryInterestDomain, evidenceLevel, etc.) stays on the server
     * and is used by the scoring engine when the answer is submitted.
     */
    private List<QuestionOptionDto> parseOptionsForClient(String optionsJson) {
        if (optionsJson == null || optionsJson.isBlank()) {
            return Collections.emptyList();
        }
        try {
            List<StoredQuestionOption> storedOptions = OBJECT_MAPPER.readValue(
                    optionsJson,
                    new TypeReference<>() {}
            );
            return storedOptions.stream()
                    .map(option -> QuestionOptionDto.builder()
                            .optionIndex(option.getOptionIndex())
                            .optionText(option.getOptionText())
                            .build())
                    .toList();
        } catch (Exception ex) {
            return Collections.emptyList();
        }
    }

    /**
     * Internal model for deserialising v3 option JSON.
     * Uses @JsonIgnoreProperties(ignoreUnknown = true) so that all the per-option
     * metadata fields (primaryInterestDomain, evidenceLevel, diagnosticRiasecCrossCheck,
     * primaryRiasecDimension, scoringReason, etc.) are silently accepted without
     * needing an explicit field for each one here.
     */
    @lombok.Getter
    @lombok.NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class StoredQuestionOption {
        private Integer optionIndex;
        private String optionText;
    }
}
