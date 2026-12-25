import com.edupath.ai.entity.Answer;
import com.edupath.ai.entity.Question;
import com.edupath.ai.entity.QuestionCategory;
import com.edupath.ai.entity.QuizSession;
import com.edupath.ai.entity.Student;
import com.edupath.ai.service.scoring.model.ParsedAnswer;
import com.edupath.ai.service.scoring.model.ScoringContext;
import com.edupath.ai.service.scoring.model.ScoringOptionMetadata;
import com.edupath.ai.service.scoring.scorer.PersonalityScorer;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TestPersonalityScoringBehavior {
    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();

        // 12 questions with the mappings from authoritative sources (PER_01_04, PER_05_08, PER_09_12)
        // Let's test with the raw arrow strings from JSON first: "→ R 0.75, C 0.25"
        String[][] rawArrows = {
            // PER-01
            {"→ R 0.75, C 0.25", "→ I 0.75, A 0.25", "→ I 0.70, S 0.30", "→ R 0.70, E 0.30"},
            // PER-02
            {"→ C 0.75, E 0.25", "→ A 0.75, S 0.25", "→ C 0.80, R 0.20", "→ A 0.70, I 0.30"},
            // PER-03
            {"→ E 0.75, C 0.25", "→ S 0.75, C 0.25", "→ S 0.75, I 0.25", "→ E 0.70, A 0.30"},
            // PER-04
            {"→ I 0.70, R 0.30", "→ A 0.75, S 0.25", "→ I 0.70, C 0.30", "→ A 0.75, E 0.25"},
            // PER-05
            {"→ C 0.75, E 0.25", "→ R 0.75, I 0.25", "→ R 0.70, E 0.30", "→ C 0.75, S 0.25"},
            // PER-06
            {"→ S 0.75, A 0.25", "→ I 0.75, C 0.25", "→ S 0.70, E 0.30", "→ I 0.70, A 0.30"},
            // PER-07
            {"→ A 0.75, I 0.25", "→ E 0.75, S 0.25", "→ E 0.70, C 0.30", "→ A 0.70, S 0.30"},
            // PER-08
            {"→ C 0.75, A 0.25", "→ I 0.75, E 0.25", "→ C 0.75, R 0.25", "→ I 0.70, S 0.30"},
            // PER-09
            {"→ E 0.75, C 0.25", "→ R 0.75, I 0.25", "→ R 0.70, C 0.30", "→ E 0.75, S 0.25"},
            // PER-10
            {"→ A 0.75, I 0.25", "→ S 0.75, I 0.25", "→ A 0.70, R 0.30", "→ S 0.70, E 0.30"},
            // PER-11
            {"→ I 0.75, C 0.25", "→ E 0.75, A 0.25", "→ I 0.70, A 0.30", "→ E 0.75, S 0.25"},
            // PER-12
            {"→ S 0.75, E 0.25", "→ C 0.75, R 0.25", "→ C 0.70, I 0.30", "→ S 0.70, A 0.30"}
        };

        System.out.println("=== TEST 1: Using Raw Arrow Strings from JSON (\"→ R 0.75, C 0.25\") ===");
        runSimulation(rawArrows, mapper);

        // Normalized format: "R: 0.75 | C: 0.25"
        String[][] normalized = new String[12][4];
        for (int i = 0; i < 12; i++) {
            for (int j = 0; j < 4; j++) {
                String s = rawArrows[i][j].replace("→ ", "").replace(", ", " | ");
                // add colons: e.g. "R 0.75 | C 0.25" -> "R: 0.75 | C: 0.25"
                String[] parts = s.split(" \\| ");
                StringBuilder sb = new StringBuilder();
                for (int p = 0; p < parts.length; p++) {
                    String[] tokens = parts[p].trim().split(" ");
                    if (p > 0) sb.append(" | ");
                    sb.append(tokens[0]).append(": ").append(tokens[1]);
                }
                normalized[i][j] = sb.toString();
            }
        }

        System.out.println("\n=== TEST 2: Using Pipe-Separated Format (\"R: 0.75 | C: 0.25\") ===");
        runSimulation(normalized, mapper);
    }

    private static void runSimulation(String[][] questionOptions, ObjectMapper mapper) throws Exception {
        Student student = new Student();
        QuizSession session = new QuizSession();
        List<ParsedAnswer> parsedAnswers = new ArrayList<>();

        // Realistic student answers: student consistently chooses Realistic & Investigative options (e.g. Option 0 in PER-01, Option 1 in PER-05, etc.)
        int[] chosenOptions = {0, 2, 0, 0, 1, 1, 0, 2, 1, 2, 0, 1}; // Realistic/Investigative oriented choices

        for (int i = 0; i < 12; i++) {
            long qId = 168 + i;
            Question q = new Question();
            q.setId(qId);
            q.setCategory(QuestionCategory.PERSONALITY_RIASEC);

            List<ScoringOptionMetadata> opts = new ArrayList<>();
            for (int j = 0; j < 4; j++) {
                ScoringOptionMetadata opt = new ScoringOptionMetadata();
                opt.setOptionIndex(j);
                opt.setOptionText("Option " + j + " text");
                opt.setMappingRaw(questionOptions[i][j]);
                opts.add(opt);
            }
            q.setOptionsJson(mapper.writeValueAsString(opts));

            Answer ans = new Answer();
            ans.setQuestion(q);
            ans.setQuizSession(session);
            ans.setSelectedOptionIndex(chosenOptions[i]);

            ScoringOptionMetadata selectedOpt = opts.get(chosenOptions[i]);
            parsedAnswers.add(new ParsedAnswer(ans, selectedOpt));
        }

        ScoringContext context = new ScoringContext(session, student, parsedAnswers);
        PersonalityScorer scorer = new PersonalityScorer();
        scorer.score(context);

        System.out.println("Riasec Profiles: " + context.getRiasecProfiles());
        System.out.println("Diagnostic Metrics:");
        for (Map.Entry<String, Object> entry : context.getDiagnosticMetrics().entrySet()) {
            if (entry.getKey().startsWith("riasec")) {
                System.out.println("  " + entry.getKey() + ": " + entry.getValue());
            }
        }
    }
}
