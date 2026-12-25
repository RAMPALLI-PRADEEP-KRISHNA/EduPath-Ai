package com.edupath.ai;

import com.edupath.ai.entity.*;
import com.edupath.ai.service.scoring.model.*;
import com.edupath.ai.service.scoring.scorer.PersonalityScorer;

import java.util.ArrayList;

public class DebugScorer {
    public static void main(String[] args) {
        ScoringContext context = new ScoringContext(null, null, new ArrayList<>());
        PersonalityScorer scorer = new PersonalityScorer();
        String fullOptionsJson = "["
                + "{\"mappingRaw\":\"R: 0.75 | C: 0.25\"},"
                + "{\"mappingRaw\":\"C: 0.75 | I: 0.25\"},"
                + "{\"mappingRaw\":\"I: 0.75 | A: 0.25\"},"
                + "{\"mappingRaw\":\"S: 0.75 | E: 0.25\"}"
                + "]";
        for (int i = 0; i < 2; i++) {
            Question q = new Question();
            q.setId((long) i);
            q.setCategory(QuestionCategory.PERSONALITY_RIASEC);
            q.setOptionsJson(fullOptionsJson);
            Answer a = new Answer();
            a.setQuestion(q);
            ScoringOptionMetadata meta = new ScoringOptionMetadata();
            meta.setMappingRaw("R: 0.75 | C: 0.25");
            context.getParsedAnswers().add(new ParsedAnswer(a, meta));
        }
        scorer.score(context);
        System.out.println("Profiles: " + context.getRiasecProfiles());
        System.out.println("Diagnostics: " + context.getDiagnosticMetrics());
    }
}
