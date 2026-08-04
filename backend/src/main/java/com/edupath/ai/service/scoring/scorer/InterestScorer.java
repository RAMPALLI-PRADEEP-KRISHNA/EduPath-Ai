package com.edupath.ai.service.scoring.scorer;

import com.edupath.ai.service.scoring.DimensionScorer;
import com.edupath.ai.service.scoring.model.ParsedAnswer;
import com.edupath.ai.service.scoring.model.ScoringContext;
import com.edupath.ai.service.scoring.model.ScoringOptionMetadata;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

@Component
public class InterestScorer implements DimensionScorer {

    @Override
    public void score(ScoringContext context) {
        Map<String, Integer> domainScores = context.getInterestDomainScores();

        for (ParsedAnswer parsed : context.getParsedAnswers()) {
            ScoringOptionMetadata metadata = parsed.getMetadata();
            if (metadata != null) {
                int weight = parseEvidenceLevel(metadata.getEvidenceLevel());
                
                if (metadata.getPrimaryInterestDomain() != null) {
                    domainScores.merge(metadata.getPrimaryInterestDomain(), weight, Integer::sum);
                }
                if (metadata.getSecondaryInterestDomain() != null) {
                    domainScores.merge(metadata.getSecondaryInterestDomain(), weight, Integer::sum);
                }
            }
        }

        int totalInterestPoints = domainScores.values().stream().mapToInt(Integer::intValue).sum();
        context.setInterestScore(BigDecimal.valueOf(Math.min(100.0, totalInterestPoints * 4.0)));
    }

    private int parseEvidenceLevel(String level) {
        if (level == null) return 0;
        switch (level.toUpperCase()) {
            case "STRONG": return 3;
            case "MODERATE": return 2;
            case "WEAK": return 1;
            default: return 0;
        }
    }
}
