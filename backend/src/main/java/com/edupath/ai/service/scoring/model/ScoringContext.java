package com.edupath.ai.service.scoring.model;

import com.edupath.ai.entity.QuizSession;
import com.edupath.ai.entity.RiasecCode;
import com.edupath.ai.entity.Student;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
public class ScoringContext {
    private final QuizSession session;
    private final Student student;
    private final List<ParsedAnswer> parsedAnswers;

    @Setter private BigDecimal aptitudeScore = BigDecimal.ZERO;
    @Setter private BigDecimal academicScore = BigDecimal.ZERO;
    @Setter private BigDecimal interestScore = BigDecimal.ZERO;
    @Setter private BigDecimal personalityScore = BigDecimal.ZERO;

    private final Map<String, Integer> interestDomainScores = new HashMap<>();
    private final Map<RiasecCode, Integer> riasecScores = new EnumMap<>(RiasecCode.class);

    private final Map<String, BigDecimal> aptitudeDomains = new HashMap<>();
    private final Map<String, BigDecimal> interestDomains = new HashMap<>();
    private final Map<String, BigDecimal> riasecProfiles = new HashMap<>();
    private final Map<String, BigDecimal> studyProfiles = new HashMap<>();
    private final Map<String, BigDecimal> situationalProfiles = new HashMap<>();
    private final Map<String, Object> mentalReadiness = new HashMap<>();
    private final Map<String, Object> externalInfluence = new HashMap<>();
    private final Map<String, Object> diagnosticMetrics = new HashMap<>();

    @Setter private int roteRiskTotal = 0;
    @Setter private boolean roteLearnerFlag = false;

    @Setter private RiasecCode primaryCode;
    @Setter private RiasecCode secondaryCode;

    public ScoringContext(QuizSession session, Student student, List<ParsedAnswer> parsedAnswers) {
        this.session = session;
        this.student = student;
        this.parsedAnswers = parsedAnswers;
        for (RiasecCode code : RiasecCode.values()) {
            this.riasecScores.put(code, 0);
        }
    }
}
