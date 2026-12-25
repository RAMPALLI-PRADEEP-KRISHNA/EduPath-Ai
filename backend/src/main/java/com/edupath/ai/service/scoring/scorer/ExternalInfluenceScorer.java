package com.edupath.ai.service.scoring.scorer;

import com.edupath.ai.entity.Question;
import com.edupath.ai.entity.QuestionCategory;
import com.edupath.ai.service.scoring.DimensionScorer;
import com.edupath.ai.service.scoring.model.ParsedAnswer;
import com.edupath.ai.service.scoring.model.ScoringContext;
import com.edupath.ai.service.scoring.model.ScoringOptionMetadata;
import org.springframework.stereotype.Component;

@Component
public class ExternalInfluenceScorer implements DimensionScorer {

    @Override
    public void score(ScoringContext context) {
        for (ParsedAnswer parsed : context.getParsedAnswers()) {
            Question q = parsed.getAnswer().getQuestion();
            if (q.getCategory() != QuestionCategory.EXTERNAL_INFLUENCE) {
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
                case "UNI-EI-01" -> context.getExternalInfluence().put("choiceOwnership", code);
                case "UNI-EI-02" -> context.getExternalInfluence().put("influenceAwareness", code);
                case "UNI-EI-03" -> context.getExternalInfluence().put("independentEvaluation", code);
                case "UNI-EI-04" -> context.getExternalInfluence().put("negotiatedChoice", code);
                default -> context.getExternalInfluence().put(qCode, code);
            }
        }
    }
}
