package com.edupath.ai.service.course;

import com.edupath.ai.entity.course.CourseProfile;
import com.edupath.ai.entity.course.StudyPairWeight;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Component
public class CourseProfileValidator {

    private static final BigDecimal TARGET_SUM = new BigDecimal("1.0000");
    private static final BigDecimal TOLERANCE = new BigDecimal("0.0100");

    private static final List<String> INTEREST_DIMS = List.of(
            "Technology & Computing", "Engineering & Applied Technology", "Science & Research",
            "Health & Life Sciences", "Business & Entrepreneurship", "Finance & Economics",
            "Creative & Design", "Communication & Media", "Social & Human Services",
            "Law, Public Policy & Society", "Data & Analytics", "Practical, Skilled & Applied Work"
    );

    private static final List<String> APTITUDE_DIMS = List.of(
            "Numerical", "Logical", "Pattern", "Analytical", "Verbal"
    );

    private static final List<String> RIASEC_DIMS = List.of(
            "R", "I", "A", "S", "E", "C"
    );

    private static final List<String> SITUATIONAL_DIMS = List.of(
            "Analytical Decision-Making", "Practical Action Orientation",
            "Stakeholder Awareness", "Trade-off & Prioritization"
    );

    private static final String[][] STUDY_PAIRS = {
            {"Structured", "Flexible"},
            {"Theory", "Application"},
            {"Independent", "Collaborative"},
            {"Deep Exploration", "Efficient Completion"},
            {"Planned", "Adaptive Response"}
    };

    public void validate(CourseProfile profile) {
        if (profile == null) {
            throw new IllegalArgumentException("CourseProfile must not be null.");
        }
        validateWeightMap("interestWeights", profile.getInterestWeights(), INTEREST_DIMS);
        validateWeightMap("aptitudeWeights", profile.getAptitudeWeights(), APTITUDE_DIMS);
        validateWeightMap("riasecWeights", profile.getRiasecWeights(), RIASEC_DIMS);
        validateStudyPairs(profile.getStudyWeights());
        validateWeightMap("situationalWeights", profile.getSituationalWeights(), SITUATIONAL_DIMS);
    }

    private void validateWeightMap(String fieldName, Map<String, BigDecimal> weights, List<String> expectedDims) {
        if (weights == null || weights.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be empty.");
        }
        BigDecimal sum = BigDecimal.ZERO;
        for (String dim : expectedDims) {
            BigDecimal value = weights.get(dim);
            if (value == null) {
                throw new IllegalArgumentException(fieldName + " is missing dimension: " + dim);
            }
            if (value.compareTo(BigDecimal.ZERO) < 0 || value.compareTo(BigDecimal.ONE) > 0) {
                throw new IllegalArgumentException(fieldName + " weight out of [0,1] range for dimension: " + dim);
            }
            sum = sum.add(value);
        }
        if (weights.size() != expectedDims.size()) {
            throw new IllegalArgumentException(fieldName + " must contain exactly " + expectedDims.size() + " canonical dimensions.");
        }
        if (sum.subtract(TARGET_SUM).abs().compareTo(TOLERANCE) > 0) {
            throw new IllegalArgumentException(fieldName + " weights must sum to 1.0000 (actual: " + sum + ").");
        }
    }

    private void validateStudyPairs(Map<String, StudyPairWeight> studyWeights) {
        if (studyWeights == null || studyWeights.size() != STUDY_PAIRS.length) {
            throw new IllegalArgumentException("studyWeights must contain exactly " + STUDY_PAIRS.length + " canonical pairs.");
        }
        for (String[] pair : STUDY_PAIRS) {
            String left = pair[0];
            String right = pair[1];
            StudyPairWeight weight = findStudyPair(studyWeights, left, right);
            if (weight == null) {
                throw new IllegalArgumentException("studyWeights is missing canonical pair: " + left + " vs " + right);
            }
            if (weight.getLeftWeight() == null || weight.getRightWeight() == null) {
                throw new IllegalArgumentException("studyWeights pair weights must not be null for: " + left + " vs " + right);
            }
            if (weight.getLeftWeight().compareTo(BigDecimal.ZERO) < 0
                    || weight.getRightWeight().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("studyWeights pair weights must be non-negative for: " + left + " vs " + right);
            }
            BigDecimal pairSum = weight.getLeftWeight().add(weight.getRightWeight());
            if (pairSum.subtract(TARGET_SUM).abs().compareTo(TOLERANCE) > 0) {
                throw new IllegalArgumentException("studyWeights pair " + left + " vs " + right + " must sum to 1.0000 (actual: " + pairSum + ").");
            }
        }
    }

    private StudyPairWeight findStudyPair(Map<String, StudyPairWeight> studyWeights, String left, String right) {
        String keyVs = left + " vs " + right;
        if (studyWeights.containsKey(keyVs)) {
            return studyWeights.get(keyVs);
        }
        for (StudyPairWeight candidate : studyWeights.values()) {
            if (candidate != null
                    && left.equalsIgnoreCase(candidate.getLeftDimension())
                    && right.equalsIgnoreCase(candidate.getRightDimension())) {
                return candidate;
            }
        }
        return null;
    }
}
