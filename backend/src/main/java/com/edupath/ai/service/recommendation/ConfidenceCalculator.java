package com.edupath.ai.service.recommendation;

import com.edupath.ai.entity.FeatureSnapshot;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class ConfidenceCalculator {

    /**
     * Calculates the confidence score (0-100%) based on the agreement between the 4 dimensions.
     * High agreement (low variance between Interest, Aptitude, Personality) = High Confidence.
     * Conflicting evidence (high variance) = Low Confidence.
     */
    public BigDecimal calculateConfidence(FeatureSnapshot snapshot) {
        double interest = snapshot.getInterestScore() != null ? snapshot.getInterestScore().doubleValue() : 0.0;
        double aptitude = snapshot.getAptitudeScore() != null ? snapshot.getAptitudeScore().doubleValue() : 0.0;
        double personality = snapshot.getPersonalityScore() != null ? snapshot.getPersonalityScore().doubleValue() : 0.0;

        // Calculate variance. If all three are high or all three are low, variance is low.
        // Wait, if all three are low, confidence that the primary domain is a strong fit is low.
        // We want absolute magnitude + agreement.
        
        double avg = (interest + aptitude + personality) / 3.0;
        
        // Calculate standard deviation as a penalty
        double variance = (Math.pow(interest - avg, 2) + Math.pow(aptitude - avg, 2) + Math.pow(personality - avg, 2)) / 3.0;
        double stdDev = Math.sqrt(variance);

        // Base confidence starts at the average magnitude (0-100)
        double confidence = avg;

        // Apply penalty for high disagreement (stdDev max is around 47 if 100,0,0)
        confidence = confidence - (stdDev * 0.5); 

        // If parent pressure is detected, reduce confidence slightly as it clouds genuine signals
        if (Boolean.TRUE.equals(snapshot.getParentPressureFlag())) {
            confidence -= 10.0;
        }

        // Bound between 0 and 100
        confidence = Math.max(0.0, Math.min(100.0, confidence));

        return BigDecimal.valueOf(confidence).setScale(2, RoundingMode.HALF_UP);
    }
}
