package com.edupath.ai.service.scoring;

import com.edupath.ai.entity.*;
import com.edupath.ai.repository.AnswerRepository;
import com.edupath.ai.repository.FeatureSnapshotRepository;
import com.edupath.ai.repository.QuizSessionRepository;
import com.edupath.ai.service.scoring.model.ParsedAnswer;
import com.edupath.ai.service.scoring.model.ScoringContext;
import com.edupath.ai.service.scoring.model.ScoringOptionMetadata;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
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
    private final FeatureSnapshotRepository featureSnapshotRepository;
    private final List<DimensionScorer> dimensionScorers;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public void scoreSession(QuizSession session) {
        log.info("Starting modular scoring for session: {}", session.getId());

        List<Answer> answers = answerRepository.findByQuizSession(session);
        List<ParsedAnswer> parsedAnswers = parseAnswers(answers);

        ScoringContext context = new ScoringContext(session, session.getStudent(), parsedAnswers);

        for (DimensionScorer scorer : dimensionScorers) {
            scorer.score(context);
        }

        applyScoresToSession(session, context);

        session.setStatus(QuizSessionStatus.SCORED);
        session.setScoredAt(LocalDateTime.now());
        quizSessionRepository.save(session);

        try {
            FeatureSnapshot snapshot = featureSnapshotRepository.findByQuizSession(session)
                    .orElseGet(() -> {
                        FeatureSnapshot newSnap = new FeatureSnapshot();
                        newSnap.setQuizSession(session);
                        return newSnap;
                    });

            snapshot.setAptitudeDomainsJson(objectMapper.writeValueAsString(context.getAptitudeDomains()));
            snapshot.setInterestProfileJson(objectMapper.writeValueAsString(context.getInterestDomains()));
            snapshot.setRiasecProfileJson(objectMapper.writeValueAsString(context.getRiasecProfiles()));
            snapshot.setStudyProfileJson(objectMapper.writeValueAsString(context.getStudyProfiles()));
            snapshot.setSituationalProfileJson(objectMapper.writeValueAsString(context.getSituationalProfiles()));
            snapshot.setMentalReadinessJson(objectMapper.writeValueAsString(context.getMentalReadiness()));
            snapshot.setExternalInfluenceJson(objectMapper.writeValueAsString(context.getExternalInfluence()));
            snapshot.setDiagnosticMetricsJson(objectMapper.writeValueAsString(context.getDiagnosticMetrics()));

            snapshot.setAssessmentVersion("UNIVERSITY_V2");
            snapshot.setScoringVersion("2.0");

            Object v2Primary = context.getDiagnosticMetrics().get("riasecPrimary");
            if (v2Primary instanceof String s && matchesRiasecEnum(s)) {
                snapshot.setPrimaryRiasec(RiasecCode.valueOf(s));
            } else {
                snapshot.setPrimaryRiasec(context.getPrimaryCode());
            }

            Object v2Secondary = context.getDiagnosticMetrics().get("riasecSecondary");
            if (v2Secondary instanceof String s && matchesRiasecEnum(s)) {
                snapshot.setSecondaryRiasec(RiasecCode.valueOf(s));
            } else {
                snapshot.setSecondaryRiasec(context.getSecondaryCode());
            }

            if (context.getInterestScore() != null && context.getInterestScore().compareTo(BigDecimal.ZERO) > 0) {
                snapshot.setInterestScore(context.getInterestScore().setScale(2, RoundingMode.HALF_UP));
            }
            if (context.getAptitudeScore() != null && context.getAptitudeScore().compareTo(BigDecimal.ZERO) > 0) {
                snapshot.setAptitudeScore(context.getAptitudeScore().setScale(2, RoundingMode.HALF_UP));
            }
            if (context.getPersonalityScore() != null && context.getPersonalityScore().compareTo(BigDecimal.ZERO) > 0) {
                snapshot.setPersonalityScore(context.getPersonalityScore().setScale(2, RoundingMode.HALF_UP));
            }
            if (context.getAcademicScore() != null && context.getAcademicScore().compareTo(BigDecimal.ZERO) > 0) {
                snapshot.setAcademicScore(context.getAcademicScore().setScale(2, RoundingMode.HALF_UP));
            }

            snapshot.setRoteLearnerFlag(context.isRoteLearnerFlag());
            V2SessionMetricsHelper.applyToEntities(
                    session,
                    snapshot,
                    context.getInterestDomains(),
                    context.getRiasecProfiles(),
                    context.getStudyProfiles(),
                    context.getMentalReadiness()
            );
            quizSessionRepository.save(session);
            featureSnapshotRepository.save(snapshot);
            log.info("Modular scoring complete and FeatureSnapshot saved for session: {}", session.getId());
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize V2 FeatureSnapshot profiles for session: {}", session.getId(), e);
            throw new RuntimeException("JSON serialization failed for V2 profiles", e);
        }
    }

    private boolean matchesRiasecEnum(String code) {
        try {
            RiasecCode.valueOf(code);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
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
                        ans.getQuestion().getOptionsJson(), new TypeReference<>() {}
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

        session.setScoreR(BigDecimal.valueOf(context.getRiasecScores().get(RiasecCode.R)));
        session.setScoreI(BigDecimal.valueOf(context.getRiasecScores().get(RiasecCode.I)));
        session.setScoreA(BigDecimal.valueOf(context.getRiasecScores().get(RiasecCode.A)));
        session.setScoreS(BigDecimal.valueOf(context.getRiasecScores().get(RiasecCode.S)));
        session.setScoreE(BigDecimal.valueOf(context.getRiasecScores().get(RiasecCode.E)));
        session.setScoreC(BigDecimal.valueOf(context.getRiasecScores().get(RiasecCode.C)));

        session.setPrimaryCode(context.getPrimaryCode());
        session.setSecondaryCode(context.getSecondaryCode());
        session.setRoteLearningFlag(context.isRoteLearnerFlag());
    }
}
