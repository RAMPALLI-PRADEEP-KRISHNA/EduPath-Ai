package com.edupath.ai.service.scoring.scorer;

import com.edupath.ai.service.scoring.DimensionScorer;
import com.edupath.ai.service.scoring.model.ParsedAnswer;
import com.edupath.ai.service.scoring.model.ScoringContext;
import com.edupath.ai.service.scoring.model.ScoringOptionMetadata;
import org.springframework.stereotype.Component;

@Component
public class ComfortPerformanceScorer implements DimensionScorer {

    @Override
    public void score(ScoringContext context) {
        int roteRiskTotal = 0;

        for (ParsedAnswer parsed : context.getParsedAnswers()) {
            ScoringOptionMetadata metadata = parsed.getMetadata();
            if (metadata != null && metadata.getRoteRiskSignal() != null) {
                roteRiskTotal += metadata.getRoteRiskSignal();
            }
        }

        context.setRoteRiskTotal(roteRiskTotal);
    }
}
