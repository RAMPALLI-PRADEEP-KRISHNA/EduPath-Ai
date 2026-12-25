package com.edupath.ai.listener;

import com.edupath.ai.entity.QuizSession;
import com.edupath.ai.event.QuizSubmittedEvent;
import com.edupath.ai.repository.QuizSessionRepository;
import com.edupath.ai.service.recommendation.v2.V2RecommendationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class QuizSubmittedEventListener {

    private final QuizSessionRepository quizSessionRepository;
    private final V2RecommendationService v2RecommendationService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onQuizSubmitted(QuizSubmittedEvent event) {
        Long sessionId = event.getSessionId();
        log.info("[SessionId: {}] Handling QuizSubmittedEvent AFTER_COMMIT for V2 recommendation generation.", sessionId);

        try {
            QuizSession session = quizSessionRepository.findById(sessionId).orElse(null);
            if (session == null) {
                log.warn("[SessionId: {}] QuizSession not found during AFTER_COMMIT V2 handling.", sessionId);
                return;
            }
            v2RecommendationService.generateAndPersistRecommendations(session);
        } catch (Exception e) {
            log.warn("[SessionId: {}] V2 post-commit recommendation generation failed.", sessionId, e);
        }
    }
}
