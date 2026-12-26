package com.edupath.ai.service.scoring;

import com.edupath.ai.entity.*;
import com.edupath.ai.service.scoring.model.ParsedAnswer;
import com.edupath.ai.service.scoring.model.ScoringContext;
import com.edupath.ai.service.scoring.model.ScoringOptionMetadata;
import com.edupath.ai.service.scoring.scorer.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ScorerAndParserUnitTest {

    private ScoringOptionMetadata meta(int index, String mappingRaw) {
        ScoringOptionMetadata m = new ScoringOptionMetadata();
        m.setOptionIndex(index);
        m.setMappingRaw(mappingRaw);
        return m;
    }

    @Test
    void mappingParser_parsesPermissiveNumericAndCanonicalRiasec() {
        Map<String, Double> permissive = MappingParser.parsePermissiveNumericMapping(
                "Technology & Computing: 0.70 | Data & Analytics: 0.30"
        );
        assertEquals(0.70, permissive.get("Technology & Computing"), 0.0001);
        assertEquals(0.30, permissive.get("Data & Analytics"), 0.0001);

        Map<String, Double> riasec = MappingParser.parseCanonicalRiasecMapping("I: 0.60 | R: 0.40");
        assertEquals(0.60, riasec.get("I"), 0.0001);
        assertEquals(0.40, riasec.get("R"), 0.0001);

        assertThrows(IllegalArgumentException.class,
                () -> MappingParser.parseCanonicalRiasecMapping("X: 1.00"));
        assertThrows(IllegalArgumentException.class,
                () -> MappingParser.parseCanonicalRiasecMapping("I: 0.50 | R: 0.20"));
    }

    @Test
    void personalityScorer_tracksFourTierStatusAndQuestionLevelOpportunities() {
        String optionsJson = """
                [
                  {"index":0,"optionText":"Opt0","mappingRaw":"I: 0.70 | R: 0.30"},
                  {"index":1,"optionText":"Opt1","mappingRaw":"I: 0.50 | R: 0.50"},
                  {"index":2,"optionText":"Opt2","mappingRaw":"I: 0.60 | A: 0.40"},
                  {"index":3,"optionText":"Opt3","mappingRaw":"S: 1.00"}
                ]
                """;
        Question q1 = Question.builder().category(QuestionCategory.PERSONALITY).optionsJson(optionsJson).build();
        Question q2 = Question.builder().category(QuestionCategory.PERSONALITY).optionsJson(optionsJson).build();
        Question q3 = Question.builder().category(QuestionCategory.PERSONALITY).optionsJson(optionsJson).build();

        ScoringOptionMetadata selectedI = meta(0, "I: 0.70 | R: 0.30");
        ScoringOptionMetadata selectedA = meta(2, "I: 0.60 | A: 0.40");

        ScoringContext context = new ScoringContext(null, null, List.of(
                new ParsedAnswer(Answer.builder().question(q1).selectedOptionIndex(0).build(), selectedI),
                new ParsedAnswer(Answer.builder().question(q2).selectedOptionIndex(0).build(), selectedI),
                new ParsedAnswer(Answer.builder().question(q3).selectedOptionIndex(2).build(), selectedA)
        ));

        new PersonalityScorer().score(context);

        @SuppressWarnings("unchecked")
        Map<String, Integer> opportunities = (Map<String, Integer>) context.getDiagnosticMetrics().get("riasecOpportunityCounts");
        @SuppressWarnings("unchecked")
        Map<String, Integer> endorsements = (Map<String, Integer>) context.getDiagnosticMetrics().get("riasecEvidenceCounts");
        @SuppressWarnings("unchecked")
        Map<String, String> statuses = (Map<String, String>) context.getDiagnosticMetrics().get("riasecMeasurementStatus");

        // I appears in 3 options of each question -> still only 1 opportunity per question = 3 total
        assertEquals(3, opportunities.get("I"));
        assertEquals(3, endorsements.get("I"));
        assertEquals("SUFFICIENT_EVIDENCE", statuses.get("I"));

        assertEquals(3, opportunities.get("A"));
        assertEquals(1, endorsements.get("A"));
        assertEquals("LOW_EVIDENCE", statuses.get("A"));

        assertEquals(3, opportunities.get("S"));
        assertEquals(0, endorsements.getOrDefault("S", 0));
        assertEquals("MEASURED_ZERO_PREFERENCE", statuses.get("S"));
        assertEquals(new BigDecimal("0.00"), context.getRiasecProfiles().get("S"));

        assertEquals(0, opportunities.getOrDefault("E", 0));
        assertEquals("UNMEASURED", statuses.get("E"));
        assertEquals(new BigDecimal("0.00"), context.getRiasecProfiles().get("E"));
    }

    @Test
    void domainScorers_computeInterestAptitudeStudyAndSituationalScores() {
        String intOptions = """
                [
                  {"index":0,"optionText":"Tech","mappingRaw":"Technology & Computing: 1.00"},
                  {"index":1,"optionText":"Biz","mappingRaw":"Business & Entrepreneurship: 1.00"}
                ]
                """;
        Question intQ = Question.builder().category(QuestionCategory.INTEREST).optionsJson(intOptions).build();

        Question aptNum = Question.builder().category(QuestionCategory.APTITUDE).aptitudeDomain("Numerical").build();
        Question aptLog = Question.builder().category(QuestionCategory.APTITUDE).aptitudeDomain("Logical").build();

        String stuOptions = """
                [
                  {"index":0,"optionText":"Struct","mappingRaw":"Structured: 1.00"},
                  {"index":1,"optionText":"Flex","mappingRaw":"Flexible: 1.00"}
                ]
                """;
        Question stuQ = Question.builder().category(QuestionCategory.STUDY_PERFORMANCE).optionsJson(stuOptions).build();

        String sitOptions = """
                [
                  {"index":0,"optionText":"Analyt","mappingRaw":"Analytical Decision-Making: 1.00"},
                  {"index":1,"optionText":"Stake","mappingRaw":"Stakeholder Awareness: 1.00"}
                ]
                """;
        Question sitQ = Question.builder().category(QuestionCategory.SITUATIONAL).optionsJson(sitOptions).build();

        ScoringContext context = new ScoringContext(null, null, List.of(
                new ParsedAnswer(Answer.builder().question(intQ).selectedOptionIndex(0).build(), meta(0, "Technology & Computing: 1.00")),
                new ParsedAnswer(Answer.builder().question(aptNum).selectedOptionIndex(0).isCorrect(true).build(), null),
                new ParsedAnswer(Answer.builder().question(aptLog).selectedOptionIndex(1).isCorrect(false).build(), null),
                new ParsedAnswer(Answer.builder().question(stuQ).selectedOptionIndex(0).build(), meta(0, "Structured: 1.00")),
                new ParsedAnswer(Answer.builder().question(sitQ).selectedOptionIndex(0).build(), meta(0, "Analytical Decision-Making: 1.00"))
        ));

        new InterestScorer().score(context);
        new AptitudeScorer().score(context);
        new StudyPerformanceScorer().score(context);
        new SituationalScorer().score(context);

        assertEquals(new BigDecimal("100.00"), context.getInterestDomains().get("Technology & Computing"));
        assertEquals(new BigDecimal("0.00"), context.getInterestDomains().get("Business & Entrepreneurship"));
        assertEquals(new BigDecimal("50.00"), context.getAptitudeScore());
        assertEquals(new BigDecimal("100.00"), context.getAptitudeDomains().get("Numerical"));
        assertEquals(new BigDecimal("0.00"), context.getAptitudeDomains().get("Logical"));
        assertEquals(new BigDecimal("100.00"), context.getStudyProfiles().get("Structured"));
        assertEquals(new BigDecimal("100.00"), context.getSituationalProfiles().get("Analytical Decision-Making"));
    }

    @Test
    void careerClarity_derivesNonZeroScoreAnd4DMetricsFromV2Snapshot() {
        com.edupath.ai.dto.quiz.QuizSessionResponse resp = com.edupath.ai.dto.quiz.QuizSessionResponse.builder()
                .id(16L)
                .status(QuizSessionStatus.SCORED)
                .aptitudeScore(new BigDecimal("16.67"))
                .interestScore(BigDecimal.ZERO)
                .personalityScore(BigDecimal.ZERO)
                .academicScore(BigDecimal.ZERO)
                .careerClarity(null)
                .build();

        FeatureSnapshot snapshot = FeatureSnapshot.builder()
                .interestProfileJson("{\"Practical, Skilled & Applied Work\":80.0,\"Business & Entrepreneurship\":20.0,\"Data & Analytics\":60.0}")
                .riasecProfileJson("{\"R\":75.0,\"A\":55.0,\"I\":40.0,\"S\":20.0,\"E\":0.0,\"C\":30.0}")
                .studyProfileJson("{\"Structured\":80.0,\"Theory\":60.0,\"Planned\":70.0,\"Deep Exploration\":50.0}")
                .mentalReadinessJson("{\"cognitiveStamina\":\"MODERATE_CLARITY_NARROWED\",\"decisionCommitment\":\"DEFERRED_COMMITMENT\"}")
                .build();

        V2SessionMetricsHelper.enrichFromSnapshotIfNeeded(resp, snapshot);

        assertNotNull(resp.getCareerClarityScore());
        assertNotNull(resp.getCareerClarity());
        assertTrue(resp.getCareerClarityScore() > 0 && resp.getCareerClarityScore() <= 100);
        assertTrue(resp.getInterestScore().compareTo(BigDecimal.ZERO) > 0);
        assertTrue(resp.getPersonalityScore().compareTo(BigDecimal.ZERO) > 0);
        assertTrue(resp.getAcademicScore().compareTo(BigDecimal.ZERO) > 0);
    }
}
