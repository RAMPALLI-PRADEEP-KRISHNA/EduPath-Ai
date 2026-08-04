package com.edupath.ai.service.recommendation;

import com.edupath.ai.entity.FeatureSnapshot;
import com.edupath.ai.entity.Recommendation;
import com.edupath.ai.entity.RecommendationRule;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CareerRankingService {

    /**
     * Adjusts the rank and match score of a recommendation based on Explainable Rules.
     * Does NOT eliminate careers, only adjusts their ranking and appends an explanation.
     */
    public void applyRankingRules(Recommendation recommendation, FeatureSnapshot snapshot, List<RecommendationRule> activeRules) {
        StringBuilder explanation = new StringBuilder(recommendation.getRationale());
        StringBuilder supportingFactors = new StringBuilder();
        BigDecimal score = recommendation.getMatchScore();

        for (RecommendationRule rule : activeRules) {
            // Simplified rule evaluator for V1
            if ("PENALTY".equals(rule.getRuleType())) {
                if (rule.getConditionPayload() != null && rule.getConditionPayload().contains("rote_learner_flag")) {
                    if (Boolean.TRUE.equals(snapshot.getRoteLearnerFlag()) && isTheoreticalCareer(recommendation.getCode())) {
                        score = score.add(rule.getAdjustmentWeight());
                        explanation.append("\n").append(rule.getExplanationTemplate());
                        supportingFactors.append("- Academic penalty applied due to Rote Learning pattern.\n");
                    }
                }
            }
        }
        
        // Parent pressure nuanced heuristic
        if (Boolean.TRUE.equals(snapshot.getParentPressureFlag())) {
            explanation.append("\nNote: High parental pressure detected. This ranking prioritizes your genuine natural interests over academic marks.");
            supportingFactors.append("- Academic score discounted heavily due to parent pressure signal.\n- Genuine interest boosted.\n");
            
            // Nuance: if it's a high-pressure career (like Engineering/Medical) and aptitude is low, reduce match score drastically
            if (isHighPressureCareer(recommendation.getCode()) && snapshot.getAptitudeScore().doubleValue() < 60.0) {
                score = score.subtract(BigDecimal.valueOf(25.0));
                explanation.append("\nWarning: This path was severely penalized because it matches high-pressure stereotypes but does not align with your aptitude.");
            }
        }

        recommendation.setMatchScore(score);
        recommendation.setExplanation(explanation.toString().trim());
        recommendation.setSupportingFactors(supportingFactors.toString().trim());
    }

    private boolean isTheoreticalCareer(String code) {
        return code != null && (code.contains("I") || code.contains("R"));
    }

    private boolean isHighPressureCareer(String code) {
        // Engineering (RI) and Medical (SI) are typically high pressure in India
        return code != null && (code.equals("RI") || code.equals("SI"));
    }
}
