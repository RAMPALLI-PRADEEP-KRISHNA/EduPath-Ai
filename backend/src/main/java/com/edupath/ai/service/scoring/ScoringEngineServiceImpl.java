package com.edupath.ai.service.scoring;

import com.edupath.ai.entity.Answer;
import com.edupath.ai.entity.QuestionCategory;
import com.edupath.ai.entity.QuizSession;
import com.edupath.ai.entity.QuizSessionStatus;
import com.edupath.ai.repository.AnswerRepository;
import com.edupath.ai.repository.QuizSessionRepository;
import com.edupath.ai.service.scoring.model.ParsedAnswer;
import com.edupath.ai.service.scoring.model.ScoringContext;
import com.edupath.ai.service.scoring.model.ScoringOptionMetadata;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScoringEngineServiceImpl implements ScoringEngineService {

    private final AnswerRepository answerRepository;
    private final QuizSessionRepository quizSessionRepository;
    private final com.edupath.ai.repository.FeatureSnapshotRepository featureSnapshotRepository;
    private final List<DimensionScorer> dimensionScorers;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    @Transactional
    public void scoreSession(QuizSession session) {
        log.info("Starting modular scoring for session: {}", session.getId());

        List<Answer> answers = answerRepository.findByQuizSession(session);
        List<ParsedAnswer> parsedAnswers = parseAnswers(answers);

        ScoringContext context = new ScoringContext(session, session.getStudent(), parsedAnswers);

        // Execute all independent dimension scorers
        for (DimensionScorer scorer : dimensionScorers) {
            scorer.score(context);
        }

        // Apply calculated scores to the QuizSession entity
        applyScoresToSession(session, context);

        session.setStatus(QuizSessionStatus.SCORED);
        session.setScoredAt(LocalDateTime.now());

        quizSessionRepository.save(session);
        
        // Save Immutable Feature Snapshot for Feedback Loop
        com.edupath.ai.entity.FeatureSnapshot snapshot = com.edupath.ai.entity.FeatureSnapshot.builder()
                .quizSession(session)
                .interestScore(context.getInterestScore().setScale(2, RoundingMode.HALF_UP))
                .aptitudeScore(context.getAptitudeScore().setScale(2, RoundingMode.HALF_UP))
                .personalityScore(context.getPersonalityScore().setScale(2, RoundingMode.HALF_UP))
                .academicScore(context.getAcademicScore().setScale(2, RoundingMode.HALF_UP))
                .primaryRiasec(context.getPrimaryCode())
                .secondaryRiasec(context.getSecondaryCode())
                .parentPressureFlag(false) // Assuming false for now or extracted if implemented
                .roteLearnerFlag(context.isRoteLearnerFlag())
                .build();
        featureSnapshotRepository.save(snapshot);

        log.info("Modular scoring complete and FeatureSnapshot saved for session: {}", session.getId());
    }

    private List<ParsedAnswer> parseAnswers(List<Answer> answers) {
        List<ParsedAnswer> parsed = new ArrayList<>();
        for (Answer ans : answers) {
            if (ans.getQuestion().getCategory() == QuestionCategory.APTITUDE) {
                parsed.add(new ParsedAnswer(ans, null));
                continue;
            }

            try {
                List<ScoringOptionMetadata> options = objectMapper.readValue(
                        ans.getQuestion().getOptionsJson(),
                        new TypeReference<>() {}
                );

                ScoringOptionMetadata selected = options.stream()
                        .filter(o -> o.getOptionIndex().equals(ans.getSelectedOptionIndex()))
                        .findFirst()
                        .orElse(null);

                parsed.add(new ParsedAnswer(ans, selected));
            } catch (Exception e) {
                log.error("Failed to parse options_json for question {}", ans.getQuestion().getId(), e);
                parsed.add(new ParsedAnswer(ans, null));
            }
        }
        return parsed;
    }

    private void applyScoresToSession(QuizSession session, ScoringContext context) {
        session.setAptitudeScore(context.getAptitudeScore().setScale(2, RoundingMode.HALF_UP));
        session.setInterestScore(context.getInterestScore().setScale(2, RoundingMode.HALF_UP));
        session.setPersonalityScore(context.getPersonalityScore().setScale(2, RoundingMode.HALF_UP));
        session.setAcademicScore(context.getAcademicScore().setScale(2, RoundingMode.HALF_UP));

        session.setScoreR(java.math.BigDecimal.valueOf(context.getRiasecScores().get(com.edupath.ai.entity.RiasecCode.R)));
        session.setScoreI(java.math.BigDecimal.valueOf(context.getRiasecScores().get(com.edupath.ai.entity.RiasecCode.I)));
        session.setScoreA(java.math.BigDecimal.valueOf(context.getRiasecScores().get(com.edupath.ai.entity.RiasecCode.A)));
        session.setScoreS(java.math.BigDecimal.valueOf(context.getRiasecScores().get(com.edupath.ai.entity.RiasecCode.S)));
        session.setScoreE(java.math.BigDecimal.valueOf(context.getRiasecScores().get(com.edupath.ai.entity.RiasecCode.E)));
        session.setScoreC(java.math.BigDecimal.valueOf(context.getRiasecScores().get(com.edupath.ai.entity.RiasecCode.C)));

        session.setPrimaryCode(context.getPrimaryCode());
        session.setSecondaryCode(context.getSecondaryCode());
        session.setRoteLearningFlag(context.isRoteLearnerFlag());
    }
}
