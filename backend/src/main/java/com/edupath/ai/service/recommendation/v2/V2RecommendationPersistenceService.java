package com.edupath.ai.service.recommendation.v2;

import com.edupath.ai.entity.QuizSession;
import com.edupath.ai.entity.V2Recommendation;
import com.edupath.ai.entity.course.Course;
import com.edupath.ai.entity.course.CourseProfile;
import com.edupath.ai.repository.V2RecommendationRepository;
import com.edupath.ai.repository.course.CourseProfileRepository;
import com.edupath.ai.repository.course.CourseRepository;
import com.edupath.ai.service.recommendation.v2.model.CourseRecommendationExplanation;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class V2RecommendationPersistenceService {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private final V2RecommendationRepository v2RecommendationRepository;
    private final CourseProfileRepository courseProfileRepository;
    private final CourseRepository courseRepository;
    private final ObjectMapper objectMapper;

    private BigDecimal toUnitInterval(BigDecimal pct) {
        if (pct == null) return null;
        return pct.divide(HUNDRED, 4, RoundingMode.HALF_UP);
    }

    private BigDecimal toPercentage(BigDecimal unit) {
        if (unit == null) return null;
        return unit.multiply(HUNDRED).setScale(2, RoundingMode.HALF_UP);
    }

    @Transactional
    public void persistRecommendations(QuizSession session, String assessmentVersion, String scoringVersion, List<CourseRecommendationExplanation> explanations) {
        if (v2RecommendationRepository.existsByQuizSessionId(session.getId())) {
            log.info("[SessionId: {}] V2 Recommendations already persisted. Skipping duplicate persistence.", session.getId());
            return;
        }

        List<V2Recommendation> entities = new ArrayList<>();
        int rank = 1;

        for (CourseRecommendationExplanation exp : explanations) {
            Course course = courseRepository.findById(exp.getCourseId())
                    .orElseThrow(() -> new RuntimeException("Course not found for ID: " + exp.getCourseId()));

            CourseProfile profile = courseProfileRepository.findById(exp.getCourseProfileId())
                    .orElseThrow(() -> new RuntimeException("CourseProfile not found for ID: " + exp.getCourseProfileId()));

            try {
                V2Recommendation rec = V2Recommendation.builder()
                        .quizSession(session)
                        .course(course)
                        .courseProfile(profile)
                        .assessmentVersion(assessmentVersion)
                        .scoringVersion(scoringVersion)
                        .rankOrder(rank++)
                        .courseFit(toUnitInterval(exp.getCourseFit()))
                        .interestCompatibility(toUnitInterval(exp.getInterestCompatibility()))
                        .aptitudeCompatibility(toUnitInterval(exp.getAptitudeCompatibility()))
                        .riasecCompatibility(toUnitInterval(exp.getRiasecCompatibility()))
                        .studyCompatibility(toUnitInterval(exp.getStudyCompatibility()))
                        .situationalCompatibility(toUnitInterval(exp.getSituationalCompatibility()))
                        .strengthsJson(objectMapper.writeValueAsString(exp.getStrengths()))
                        .areasToExploreJson(objectMapper.writeValueAsString(exp.getAreasToExplore()))
                        .contextJson(objectMapper.writeValueAsString(exp.getContext()))
                        .careerPathwaysJson(objectMapper.writeValueAsString(exp.getCareerPathways()))
                        .build();

                entities.add(rec);
            } catch (JsonProcessingException e) {
                log.error("[SessionId: {}] Failed to serialize explanation structure.", session.getId(), e);
                throw new RuntimeException("Failed to serialize V2 recommendation structures.", e);
            }
        }

        v2RecommendationRepository.saveAll(entities);
        log.info("[SessionId: {}] Persisted {} V2 recommendations.", session.getId(), entities.size());
    }

    @Transactional(readOnly = true)
    public List<CourseRecommendationExplanation> loadRecommendations(Long sessionId) {
        List<V2Recommendation> recs = v2RecommendationRepository.findByQuizSessionIdOrderByRankOrderAsc(sessionId);

        if (recs.isEmpty()) {
            return Collections.emptyList();
        }

        List<CourseRecommendationExplanation> explanations = new ArrayList<>();
        for (V2Recommendation rec : recs) {
            try {
                List<CourseRecommendationExplanation.ExplanationItem> strengths = objectMapper.readValue(
                        rec.getStrengthsJson(),
                        objectMapper.getTypeFactory().constructCollectionType(List.class, CourseRecommendationExplanation.ExplanationItem.class));
                List<CourseRecommendationExplanation.ExplanationItem> areasToExplore = objectMapper.readValue(
                        rec.getAreasToExploreJson(),
                        objectMapper.getTypeFactory().constructCollectionType(List.class, CourseRecommendationExplanation.ExplanationItem.class));
                List<String> context = objectMapper.readValue(
                        rec.getContextJson(),
                        objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
                List<String> careerPathways = objectMapper.readValue(
                        rec.getCareerPathwaysJson(),
                        objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));

                CourseRecommendationExplanation exp = CourseRecommendationExplanation.builder()
                        .courseId(rec.getCourse().getId())
                        .courseProfileId(rec.getCourseProfile().getId())
                        .courseName(rec.getCourse().getName())
                        .courseFit(toPercentage(rec.getCourseFit()))
                        .interestCompatibility(toPercentage(rec.getInterestCompatibility()))
                        .aptitudeCompatibility(toPercentage(rec.getAptitudeCompatibility()))
                        .riasecCompatibility(toPercentage(rec.getRiasecCompatibility()))
                        .studyCompatibility(toPercentage(rec.getStudyCompatibility()))
                        .situationalCompatibility(toPercentage(rec.getSituationalCompatibility()))
                        .strengths(strengths)
                        .areasToExplore(areasToExplore)
                        .context(context)
                        .careerPathways(careerPathways)
                        .build();

                explanations.add(exp);
            } catch (JsonProcessingException e) {
                log.error("[SessionId: {}] Failed to deserialize explanation structure.", sessionId, e);
                throw new RuntimeException("Failed to deserialize V2 recommendation structures.", e);
            }
        }
        return explanations;
    }
}
