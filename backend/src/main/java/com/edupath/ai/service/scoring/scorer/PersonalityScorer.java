package com.edupath.ai.service.scoring.scorer;

import com.edupath.ai.entity.RiasecCode;
import com.edupath.ai.service.scoring.DimensionScorer;
import com.edupath.ai.service.scoring.model.ParsedAnswer;
import com.edupath.ai.service.scoring.model.ScoringContext;
import com.edupath.ai.service.scoring.model.ScoringOptionMetadata;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class PersonalityScorer implements DimensionScorer {

    @Override
    public void score(ScoringContext context) {
        Map<RiasecCode, Integer> riasecScores = context.getRiasecScores();

        for (ParsedAnswer parsed : context.getParsedAnswers()) {
            ScoringOptionMetadata metadata = parsed.getMetadata();
            if (metadata != null) {
                int weight = parseEvidenceLevel(metadata.getEvidenceLevel());

                if (metadata.getPrimaryRiasecDimension() != null) {
                    riasecScores.merge(RiasecCode.valueOf(metadata.getPrimaryRiasecDimension()), weight, Integer::sum);
                }
                if (metadata.getDiagnosticRiasecCrossCheck() != null) {
                    riasecScores.merge(RiasecCode.valueOf(metadata.getDiagnosticRiasecCrossCheck()), weight, Integer::sum);
                }
                if (metadata.getRiasecCrossCheck() != null) {
                    riasecScores.merge(RiasecCode.valueOf(metadata.getRiasecCrossCheck()), weight, Integer::sum);
                }
            }
        }

        int totalRiasecPoints = riasecScores.values().stream().mapToInt(Integer::intValue).sum();
        context.setPersonalityScore(BigDecimal.valueOf(Math.min(100.0, totalRiasecPoints * 4.0)));

        List<RiasecCode> rankedCodes = new ArrayList<>(riasecScores.keySet());
        rankedCodes.sort((c1, c2) -> riasecScores.get(c2).compareTo(riasecScores.get(c1)));
        
        context.setPrimaryCode(rankedCodes.get(0));
        context.setSecondaryCode(rankedCodes.get(1));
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
