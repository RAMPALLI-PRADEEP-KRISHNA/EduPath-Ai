package com.edupath.ai.service.scoring.scorer;

import com.edupath.ai.entity.Question;
import com.edupath.ai.entity.QuestionCategory;
import com.edupath.ai.service.scoring.DimensionScorer;
import com.edupath.ai.service.scoring.model.ParsedAnswer;
import com.edupath.ai.service.scoring.model.ScoringContext;
import com.edupath.ai.service.scoring.model.ScoringOptionMetadata;
import org.springframework.stereotype.Component;

@Component
public class MentalReadinessScorer implements DimensionScorer {

    @Override
    public void score(ScoringContext context) {
        for (ParsedAnswer parsed : context.getParsedAnswers()) {
            Question q = parsed.getAnswer().getQuestion();
            if (q.getCategory() != QuestionCategory.MENTAL_READINESS) {
                continue;
            }
            ScoringOptionMetadata selected = parsed.getMetadata();
            if (selected == null || selected.getMappingRaw() == null) {
                continue;
            }
            String code = MappingParser.parseCategoricalMapping(selected.getMappingRaw());
            if (code == null) continue;

            String qCode = q.getQuestionIdCode() != null ? q.getQuestionIdCode() : "";
            switch (qCode) {
                case "UNI-MR-01" -> context.getMentalReadiness().put("cognitiveStamina", code);
                case "UNI-MR-02" -> context.getMentalReadiness().put("decisionCommitment", code);
                case "UNI-MR-03" -> context.getMentalReadiness().put("explorationReadiness", code);
                case "UNI-MR-04" -> context.getMentalReadiness().put("changeReadiness", code);
                default -> context.getMentalReadiness().put(qCode, code);
            }
        }
    }
}
