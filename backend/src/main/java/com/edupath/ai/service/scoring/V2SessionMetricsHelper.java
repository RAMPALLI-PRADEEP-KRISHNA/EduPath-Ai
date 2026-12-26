package com.edupath.ai.service.scoring;

import com.edupath.ai.dto.quiz.QuizSessionResponse;
import com.edupath.ai.entity.CareerClarity;
import com.edupath.ai.entity.FeatureSnapshot;
import com.edupath.ai.entity.QuizSession;
import com.edupath.ai.util.ProfileJsonUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * Deterministically derives Career Clarity (0-100) and 4D summary metrics
 * from V2 FeatureSnapshot data without altering frozen CourseFit weights.
 */
public final class V2SessionMetricsHelper {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private V2SessionMetricsHelper() {
    }

    public static void enrichFromSnapshotIfNeeded(QuizSessionResponse response, FeatureSnapshot snapshot) {
        if (response == null || snapshot == null) {
            return;
        }
        Map<String, BigDecimal> interest = ProfileJsonUtils.parseBigDecimalMap(snapshot.getInterestProfileJson());
        Map<String, BigDecimal> riasec = ProfileJsonUtils.parseBigDecimalMap(snapshot.getRiasecProfileJson());
        Map<String, BigDecimal> study = ProfileJsonUtils.parseBigDecimalMap(snapshot.getStudyProfileJson());
        Map<String, String> mentalReadiness = parseStringMap(snapshot.getMentalReadinessJson());

        if (isZeroOrNull(response.getInterestScore()) && !interest.isEmpty()) {
            response.setInterestScore(topNAverage(interest.values(), 3));
        }
        if (isZeroOrNull(response.getPersonalityScore()) && !riasec.isEmpty()) {
            response.setPersonalityScore(topNAverage(riasec.values(), 2));
        }
        if (isZeroOrNull(response.getAcademicScore()) && !study.isEmpty()) {
            response.setAcademicScore(topNAverage(study.values(), 4));
        }
        if (response.getCareerClarityScore() == null || response.getCareerClarityScore() == 0) {
            Integer clarityScore = computeCareerClarity(interest, riasec, mentalReadiness);
            if (clarityScore != null) {
                response.setCareerClarityScore(clarityScore);
                if (response.getCareerClarity() == null) {
                    response.setCareerClarity(toClarityEnum(clarityScore));
                }
            }
        }
    }

    public static void applyToEntities(
            QuizSession session,
            FeatureSnapshot snapshot,
            Map<String, BigDecimal> interest,
            Map<String, BigDecimal> riasec,
            Map<String, BigDecimal> study,
            Map<String, Object> mentalReadinessObj
    ) {
        Map<String, String> mentalReadiness = new LinkedHashMap<>();
        if (mentalReadinessObj != null) {
            mentalReadinessObj.forEach((k, v) -> {
                if (k != null && v != null) {
                    mentalReadiness.put(k, v.toString());
                }
            });
        }

        if (isZeroOrNull(session.getInterestScore()) && interest != null && !interest.isEmpty()) {
            BigDecimal val = topNAverage(interest.values(), 3);
            session.setInterestScore(val);
            if (snapshot != null) snapshot.setInterestScore(val);
        }
        if (isZeroOrNull(session.getPersonalityScore()) && riasec != null && !riasec.isEmpty()) {
            BigDecimal val = topNAverage(riasec.values(), 2);
            session.setPersonalityScore(val);
            if (snapshot != null) snapshot.setPersonalityScore(val);
        }
        if (isZeroOrNull(session.getAcademicScore()) && study != null && !study.isEmpty()) {
            BigDecimal val = topNAverage(study.values(), 4);
            session.setAcademicScore(val);
            if (snapshot != null) snapshot.setAcademicScore(val);
        }
        if (session.getCareerClarity() == null) {
            Integer clarityScore = computeCareerClarity(interest, riasec, mentalReadiness);
            if (clarityScore != null) {
                session.setCareerClarity(toClarityEnum(clarityScore));
            }
        }
    }

    private static CareerClarity toClarityEnum(int score) {
        if (score >= 75) return CareerClarity.HIGH;
        if (score >= 50) return CareerClarity.MEDIUM;
        return CareerClarity.LOW;
    }

    public static Integer computeCareerClarity(
            Map<String, BigDecimal> interest,
            Map<String, BigDecimal> riasec,
            Map<String, String> mentalReadiness
    ) {
        boolean hasInterest = interest != null && !interest.isEmpty();
        boolean hasRiasec = riasec != null && !riasec.isEmpty();
        boolean hasMr = mentalReadiness != null && !mentalReadiness.isEmpty();

        if (!hasInterest && !hasRiasec && !hasMr) {
            return null;
        }

        double mrScore = scoreMentalReadinessClarity(mentalReadiness);
        double diffScore = scoreProfileDifferentiation(interest, riasec);

        double combined = hasMr && (hasInterest || hasRiasec)
                ? (0.50 * mrScore + 0.50 * diffScore)
                : (hasMr ? mrScore : diffScore);

        int rounded = (int) Math.round(combined);
        return Math.max(1, Math.min(100, rounded));
    }

    private static double scoreMentalReadinessClarity(Map<String, String> mr) {
        if (mr == null || mr.isEmpty()) {
            return 50.0;
        }
        List<Double> signals = new ArrayList<>();
        signals.add(mapCode(mr.get("decisionCommitment"), Map.of(
                "FULL_COMMITMENT", 92.0,
                "CONDITIONAL_COMMITMENT", 72.0,
                "DEFERRED_COMMITMENT", 52.0,
                "LOW_COMMITMENT", 35.0
        ), 60.0));
        signals.add(mapCode(mr.get("cognitiveStamina"), Map.of(
                "HIGH_CLARITY_SUSTAINED", 90.0,
                "MODERATE_CLARITY_NARROWED", 68.0,
                "LOW_CLARITY_FATIGUED", 42.0
        ), 62.0));
        signals.add(mapCode(mr.get("explorationReadiness"), Map.of(
                "FOCUSED_CONTINUATION", 85.0,
                "ACTIVE_EXPLORATION", 78.0,
                "OPPORTUNISTIC_EXPLORATION", 58.0,
                "PASSIVE_AVOIDANCE", 35.0
        ), 60.0));
        signals.add(mapCode(mr.get("changeReadiness"), Map.of(
                "ADAPTIVE_CONTINUATION", 80.0,
                "IMMEDIATE_REVISION", 65.0,
                "RIGID_PERSISTENCE", 45.0
        ), 60.0));
        return signals.stream().mapToDouble(Double::doubleValue).average().orElse(60.0);
    }

    private static double mapCode(String code, Map<String, Double> table, double fallback) {
        if (code == null || code.isBlank()) return fallback;
        Double direct = table.get(code.trim().toUpperCase(Locale.ROOT));
        if (direct != null) return direct;
        String upper = code.toUpperCase(Locale.ROOT);
        if (upper.contains("FULL") || upper.contains("HIGH") || upper.contains("FOCUSED")) return 85.0;
        if (upper.contains("MODERATE") || upper.contains("ACTIVE") || upper.contains("ADAPTIVE")) return 68.0;
        if (upper.contains("DEFERRED") || upper.contains("OPPORTUNISTIC")) return 54.0;
        return fallback;
    }

    private static double scoreProfileDifferentiation(Map<String, BigDecimal> interest, Map<String, BigDecimal> riasec) {
        List<Double> parts = new ArrayList<>();
        if (riasec != null && !riasec.isEmpty()) {
            double max = riasec.values().stream().mapToDouble(BigDecimal::doubleValue).max().orElse(0.0);
            double avg = riasec.values().stream().mapToDouble(BigDecimal::doubleValue).average().orElse(0.0);
            double spread = Math.max(0.0, max - avg);
            parts.add(Math.min(100.0, 30.0 + spread * 2.2));
        }
        if (interest != null && !interest.isEmpty()) {
            double max = interest.values().stream().mapToDouble(BigDecimal::doubleValue).max().orElse(0.0);
            double avg = interest.values().stream().mapToDouble(BigDecimal::doubleValue).average().orElse(0.0);
            double spread = Math.max(0.0, max - avg);
            parts.add(Math.min(100.0, 30.0 + spread * 1.5));
        }
        return parts.stream().mapToDouble(Double::doubleValue).average().orElse(50.0);
    }

    private static BigDecimal topNAverage(Collection<BigDecimal> values, int n) {
        if (values == null || values.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        List<BigDecimal> sorted = values.stream()
                .filter(Objects::nonNull)
                .sorted(Comparator.reverseOrder())
                .limit(n)
                .toList();
        if (sorted.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal sum = sorted.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(sorted.size()), 2, RoundingMode.HALF_UP);
    }

    private static boolean isZeroOrNull(BigDecimal value) {
        return value == null || value.compareTo(BigDecimal.ZERO) == 0;
    }

    private static Map<String, String> parseStringMap(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyMap();
        }
        try {
            Map<String, Object> raw = MAPPER.readValue(json, new TypeReference<>() {});
            Map<String, String> out = new LinkedHashMap<>();
            raw.forEach((k, v) -> {
                if (k != null && v != null) {
                    out.put(k, v.toString());
                }
            });
            return out;
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }
}
