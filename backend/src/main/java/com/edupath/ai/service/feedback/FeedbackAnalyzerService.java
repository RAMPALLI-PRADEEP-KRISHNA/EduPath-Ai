package com.edupath.ai.service.feedback;

import com.edupath.ai.entity.*;
import com.edupath.ai.repository.FeedbackAnalysisRepository;
import com.edupath.ai.repository.RecommendationRuleRepository;
import com.edupath.ai.repository.StudentFeedbackRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FeedbackAnalyzerService {

    private final StudentFeedbackRepository feedbackRepository;
    private final RecommendationRuleRepository ruleRepository;
    private final FeedbackAnalysisRepository analysisRepository;

    /**
     * Scans historical feedback to find patterns where a rule caused poor outcomes.
     */
    public void analyzeFeedback(RuleVersion activeVersion) {
        log.info("Analyzing feedback for Rule Version: {}", activeVersion.getVersionName());
        
        List<RecommendationRule> activeRules = ruleRepository.findByVersion(activeVersion);
        List<StudentFeedback> feedbacks = feedbackRepository.findAll();

        if (feedbacks.isEmpty()) {
            log.info("No feedback to analyze.");
            return;
        }

        for (RecommendationRule rule : activeRules) {
            // Simplified analysis: average satisfaction for sessions where this rule triggered
            // In a full system, we parse generatedRecommendationsJson from AuditLog to confirm rule trigger
            double avgSatisfaction = feedbacks.stream()
                    .mapToInt(StudentFeedback::getSatisfactionRating)
                    .average()
                    .orElse(3.0);

            FeedbackAnalysis analysis = FeedbackAnalysis.builder()
                    .rule(rule)
                    .successRate(BigDecimal.valueOf(avgSatisfaction * 20.0)) // 1-5 scale to 20-100%
                    .status("PENDING")
                    .build();

            // Analyze high/low performing patterns
            if (avgSatisfaction < 2.5) {
                analysis.setSuggestedAction("DECREASE_WEIGHT_OR_DISABLE");
            } else if (avgSatisfaction > 4.5) {
                analysis.setSuggestedAction("INCREASE_WEIGHT");
            } else {
                analysis.setSuggestedAction("NO_CHANGE");
            }

            if (!"NO_CHANGE".equals(analysis.getSuggestedAction())) {
                analysisRepository.save(analysis);
            }
        }
    }
}
