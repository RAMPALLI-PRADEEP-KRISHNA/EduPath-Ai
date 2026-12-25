package com.edupath.ai.service.scoring.scorer;

import com.edupath.ai.entity.Question;
import com.edupath.ai.entity.QuestionCategory;
import com.edupath.ai.service.scoring.DimensionScorer;
import com.edupath.ai.service.scoring.model.ParsedAnswer;
import com.edupath.ai.service.scoring.model.ScoringContext;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class AptitudeScorer implements DimensionScorer {

    private static final List<String> CANONICAL_APTITUDE_DIMS = List.of(
            "Numerical", "Logical", "Pattern", "Analytical", "Verbal"
    );

    @Override
    public void score(ScoringContext context) {
        int totalAptitude = 0;
        int correctCount = 0;
        Map<String, int[]> domainCounts = new HashMap<>();

        for (ParsedAnswer parsed : context.getParsedAnswers()) {
            Question q = parsed.getAnswer().getQuestion();
            if (q.getCategory() == QuestionCategory.APTITUDE) {
                totalAptitude++;
                boolean isCorrect = Boolean.TRUE.equals(parsed.getAnswer().getIsCorrect());
                if (isCorrect) {
                    correctCount++;
                }

                String canonical = mapToCanonicalDomain(q.getAptitudeDomain());
                if (canonical != null) {
                    domainCounts.computeIfAbsent(canonical, k -> new int[2]);
                    domainCounts.get(canonical)[0]++;
                    if (isCorrect) {
                        domainCounts.get(canonical)[1]++;
                    }
                }
            }
        }

        if (totalAptitude > 0) {
            double overall = (correctCount * 100.0) / totalAptitude;
            context.setAptitudeScore(BigDecimal.valueOf(overall).setScale(2, RoundingMode.HALF_UP));
        }

        for (String dim : CANONICAL_APTITUDE_DIMS) {
            int[] counts = domainCounts.get(dim);
            if (counts != null && counts[0] > 0) {
                double pct = (counts[1] * 100.0) / counts[0];
                context.getAptitudeDomains().put(dim, BigDecimal.valueOf(pct).setScale(2, RoundingMode.HALF_UP));
            }
        }
    }

    private String mapToCanonicalDomain(String rawDomain) {
        if (rawDomain == null) return null;
        String lower = rawDomain.toLowerCase();
        for (String dim : CANONICAL_APTITUDE_DIMS) {
            if (lower.startsWith(dim.toLowerCase()) || lower.contains(dim.toLowerCase())) {
                return dim;
            }
        }
        return rawDomain;
    }
}
