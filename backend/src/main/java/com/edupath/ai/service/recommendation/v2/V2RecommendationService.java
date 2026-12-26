package com.edupath.ai.service.recommendation.v2;

import com.edupath.ai.entity.FeatureSnapshot;
import com.edupath.ai.entity.QuizSession;
import com.edupath.ai.entity.QuizSessionStatus;
import com.edupath.ai.entity.course.CourseProfileStatus;
import com.edupath.ai.repository.FeatureSnapshotRepository;
import com.edupath.ai.repository.course.CourseProfileRepository;
import com.edupath.ai.service.recommendation.v2.model.CourseRecommendationExplanation;
import com.edupath.ai.service.recommendation.v2.model.V2RecommendationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class V2RecommendationService {

    private final FeatureSnapshotRepository snapshotRepository;
    private final CourseProfileRepository courseProfileRepository;
    private final V2RecommendationOrchestrator orchestrator;
    private final V2RecommendationPersistenceService persistenceService;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void generateAndPersistRecommendations(QuizSession session) {
        Long sessionId = session.getId();
        log.info("[SessionId: {}] Starting V2 Recommendation generation & persistence.", sessionId);

        FeatureSnapshot snapshot = snapshotRepository.findByQuizSession(session)
                .orElseThrow(() -> new RuntimeException("FeatureSnapshot not found."));

        List<CourseRecommendationExplanation> explanations = orchestrator.generateRecommendations(session);

        if (!explanations.isEmpty()) {
            persistenceService.persistRecommendations(session, snapshot.getAssessmentVersion(), snapshot.getScoringVersion(), explanations);
        } else {
            log.warn("[SessionId: {}] V2 Recommendation engine produced 0 recommendations. Nothing to persist.", sessionId);
        }
    }

    @Transactional
    public V2RecommendationResponse inspectRecommendations(QuizSession session) {
        Long sessionId = session.getId();
        log.info("[SessionId: {}] Starting V2 Recommendation inspection.", sessionId);

        FeatureSnapshot snapshot = snapshotRepository.findByQuizSession(session)
                .orElseThrow(() -> new RuntimeException("FeatureSnapshot not found."));

        List<CourseRecommendationExplanation> explanations = persistenceService.loadRecommendations(sessionId);

        if (explanations.isEmpty()
                && session.getStatus() == QuizSessionStatus.SCORED
                && !courseProfileRepository.findByStatus(CourseProfileStatus.ACTIVE).isEmpty()) {
            log.info("[SessionId: {}] No persisted V2 recommendations found for SCORED session; generating on-demand.", sessionId);
            List<CourseRecommendationExplanation> generated = orchestrator.generateRecommendations(session);
            if (!generated.isEmpty()) {
                persistenceService.persistRecommendations(session, snapshot.getAssessmentVersion(), snapshot.getScoringVersion(), generated);
                explanations = persistenceService.loadRecommendations(sessionId);
            }
        }

        if (explanations.isEmpty()) {
            log.warn("[SessionId: {}] V2 Recommendation engine found 0 recommendations.", sessionId);
        } else {
            log.info("[SessionId: {}] Successfully retrieved {} V2 recommendations.", sessionId, explanations.size());
        }

        return V2RecommendationResponse.builder()
                .assessmentVersion(snapshot.getAssessmentVersion())
                .scoringVersion(snapshot.getScoringVersion())
                .recommendations(explanations)
                .build();
    }
}
