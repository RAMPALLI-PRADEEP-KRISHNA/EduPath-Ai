package com.edupath.ai.service.scoring.scorer;

import com.edupath.ai.entity.QuestionCategory;
import com.edupath.ai.service.scoring.DimensionScorer;
import com.edupath.ai.service.scoring.model.ParsedAnswer;
import com.edupath.ai.service.scoring.model.ScoringContext;
import com.edupath.ai.service.scoring.model.ScoringOptionMetadata;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Component
public class InterestScorer implements DimensionScorer {

    private static final List<String> CANONICAL_INTEREST_DIMS = List.of(
            "Technology & Computing", "Engineering & Applied Technology", "Science & Research",
            "Health & Life Sciences", "Business & Entrepreneurship", "Finance & Economics",
            "Creative & Design", "Communication & Media", "Social & Human Services",
            "Law, Public Policy & Society", "Data & Analytics", "Practical, Skilled & Applied Work"
    );

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void score(ScoringContext context) {
        Map<String, Double> rawScores = new HashMap<>();
        Map<String, Double> maxPossible = new HashMap<>();
        Map<String, Integer> evidenceCounts = new HashMap<>();

        for (ParsedAnswer parsed : context.getParsedAnswers()) {
            if (parsed.getAnswer().getQuestion().getCategory() == QuestionCategory.INTEREST) {
                ScoringOptionMetadata selected = parsed.getMetadata();
                if (selected != null && selected.getMappingRaw() != null) {
                    Map<String, Double> selectedWeights = MappingParser.parseNumericMapping(selected.getMappingRaw());
                    for (Map.Entry<String, Double> entry : selectedWeights.entrySet()) {
                        String domain = entry.getKey();
                        rawScores.put(domain, rawScores.getOrDefault(domain, 0.0) + entry.getValue());
                        evidenceCounts.put(domain, evidenceCounts.getOrDefault(domain, 0) + 1);
                    }
                    try {
                        List<ScoringOptionMetadata> allOptions = mapper.readValue(
                                parsed.getAnswer().getQuestion().getOptionsJson(), new TypeReference<>() {}
                        );
                        Map<String, Double> questionMax = new HashMap<>();
                        for (ScoringOptionMetadata opt : allOptions) {
                            Map<String, Double> optWeights = MappingParser.parseNumericMapping(opt.getMappingRaw());
                            for (Map.Entry<String, Double> w : optWeights.entrySet()) {
                                questionMax.put(w.getKey(), Math.max(questionMax.getOrDefault(w.getKey(), 0.0), w.getValue()));
                            }
                        }
                        for (Map.Entry<String, Double> qm : questionMax.entrySet()) {
                            maxPossible.put(qm.getKey(), maxPossible.getOrDefault(qm.getKey(), 0.0) + qm.getValue());
                        }
                    } catch (Exception ignored) {
                    }
                }
            }
        }

        for (String domain : CANONICAL_INTEREST_DIMS) {
            double raw = rawScores.getOrDefault(domain, 0.0);
            double max = maxPossible.getOrDefault(domain, 1.0);
            if (max == 0.0) max = 1.0;
            double score = (raw / max) * 100.0;
            context.getInterestDomains().put(domain, BigDecimal.valueOf(score).setScale(2, RoundingMode.HALF_UP));
        }

        context.getDiagnosticMetrics().put("interestEvidenceCounts", evidenceCounts);
    }
}
