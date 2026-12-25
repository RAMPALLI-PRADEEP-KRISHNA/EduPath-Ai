package com.edupath.ai.service.recommendation.v2;

import com.edupath.ai.entity.FeatureSnapshot;
import com.edupath.ai.entity.QuizSession;
import com.edupath.ai.entity.course.CourseProfile;
import com.edupath.ai.entity.course.CourseProfileStatus;
import com.edupath.ai.repository.FeatureSnapshotRepository;
import com.edupath.ai.repository.course.CourseProfileRepository;
import com.edupath.ai.service.recommendation.v2.model.CourseFitResult;
import com.edupath.ai.service.recommendation.v2.model.CourseRecommendationExplanation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class V2RecommendationOrchestrator {

    private final FeatureSnapshotRepository snapshotRepository;
    private final CourseRecommendationRanker ranker;
    private final CourseRecommendationExplanationService explanationService;
    private final CourseProfileRepository courseProfileRepository;

    public List<CourseRecommendationExplanation> generateRecommendations(QuizSession session) {
        Long sessionId = session.getId();
        log.info("[SessionId: {}] Orchestrating V2 Recommendation calculations.", sessionId);

        FeatureSnapshot snapshot = snapshotRepository.findByQuizSession(session)
                .orElseThrow(() -> new RuntimeException("FeatureSnapshot not found for V2 recommendations. Must run Scoring Engine first."));

        List<CourseFitResult> topCourses = ranker.generateRankedRecommendations(snapshot, 5);
        log.info("[SessionId: {}] CourseFit ranking completed. Found {} eligible courses.", sessionId, topCourses.size());

        return topCourses.stream()
                .map(fitResult -> {
                    CourseProfile profile = courseProfileRepository.findByCourseIdAndStatus(fitResult.getCourseId(), CourseProfileStatus.ACTIVE)
                            .orElseThrow(() -> new RuntimeException("Active CourseProfile not found for courseId: " + fitResult.getCourseId()));
                    return explanationService.generateExplanation(snapshot, profile, fitResult);
                })
                .collect(Collectors.toList());
    }
}
