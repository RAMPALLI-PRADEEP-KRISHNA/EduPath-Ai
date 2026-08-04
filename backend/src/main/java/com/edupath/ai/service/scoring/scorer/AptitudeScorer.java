package com.edupath.ai.service.scoring.scorer;

import com.edupath.ai.entity.QuestionCategory;
import com.edupath.ai.service.scoring.DimensionScorer;
import com.edupath.ai.service.scoring.model.ParsedAnswer;
import com.edupath.ai.service.scoring.model.ScoringContext;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class AptitudeScorer implements DimensionScorer {

    @Override
    public void score(ScoringContext context) {
        int aptitudeTotal = 0;
        int aptitudeCorrect = 0;

        for (ParsedAnswer parsed : context.getParsedAnswers()) {
            if (parsed.getAnswer().getQuestion().getCategory() == QuestionCategory.APTITUDE) {
                aptitudeTotal++;
                if (Boolean.TRUE.equals(parsed.getAnswer().getIsCorrect())) {
                    aptitudeCorrect++;
                }
            }
        }

        if (aptitudeTotal > 0) {
            context.setAptitudeScore(BigDecimal.valueOf(aptitudeCorrect * 100.0 / aptitudeTotal));
        }
    }
}
