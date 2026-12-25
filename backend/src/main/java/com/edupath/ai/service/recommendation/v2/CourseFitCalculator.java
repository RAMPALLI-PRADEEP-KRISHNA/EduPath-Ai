package com.edupath.ai.service.recommendation.v2;

import com.edupath.ai.entity.FeatureSnapshot;
import com.edupath.ai.entity.course.CourseProfile;
import com.edupath.ai.entity.course.StudyPairWeight;
import com.edupath.ai.service.recommendation.v2.model.CourseFitResult;
import com.edupath.ai.util.ProfileJsonUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CourseFitCalculator {

    private static final BigDecimal WEIGHT_INTEREST = new BigDecimal("0.30");
    private static final BigDecimal WEIGHT_APTITUDE = new BigDecimal("0.25");
    private static final BigDecimal WEIGHT_RIASEC = new BigDecimal("0.20");
    private static final BigDecimal WEIGHT_STUDY = new BigDecimal("0.15");
    private static final BigDecimal WEIGHT_SITUATIONAL = new BigDecimal("0.10");
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal WEIGHT_TOLERANCE = new BigDecimal("0.01");

    private static final List<String> INTEREST_DIMS = Arrays.asList(
            "Technology & Computing", "Engineering & Applied Technology", "Science & Research",
            "Health & Life Sciences", "Business & Entrepreneurship", "Finance & Economics",
            "Creative & Design", "Communication & Media", "Social & Human Services",
            "Law, Public Policy & Society", "Data & Analytics", "Practical, Skilled & Applied Work"
    );

    private static final List<String> APTITUDE_DIMS = Arrays.asList(
            "Numerical", "Logical", "Pattern", "Analytical", "Verbal"
    );

    private static final List<String> RIASEC_DIMS = Arrays.asList(
            "R", "I", "A", "S", "E", "C"
    );

    private static final List<String> SITUATIONAL_DIMS = Arrays.asList(
            "Analytical Decision-Making", "Practical Action Orientation", "Stakeholder Awareness", "Trade-off & Prioritization"
    );

    private static final String[][] STUDY_PAIRS = {
            {"Structured", "Flexible"},
            {"Theory", "Application"},
            {"Independent", "Collaborative"},
            {"Deep Exploration", "Efficient Completion"},
            {"Planned", "Adaptive Response"}
    };

    public CourseFitResult calculateFit(FeatureSnapshot studentSnapshot, CourseProfile courseProfile) {
        if (studentSnapshot == null || courseProfile == null) {
            throw new IllegalArgumentException("Snapshot and CourseProfile must not be null");
        }

        Map<String, BigDecimal> studentInterest = ProfileJsonUtils.parseBigDecimalMap(studentSnapshot.getInterestProfileJson());
        Map<String, BigDecimal> studentAptitude = ProfileJsonUtils.parseBigDecimalMap(studentSnapshot.getAptitudeDomainsJson());
        Map<String, BigDecimal> studentRiasec = ProfileJsonUtils.parseBigDecimalMap(studentSnapshot.getRiasecProfileJson());
        Map<String, BigDecimal> studentStudy = ProfileJsonUtils.parseBigDecimalMap(studentSnapshot.getStudyProfileJson());
        Map<String, BigDecimal> studentSituational = ProfileJsonUtils.parseBigDecimalMap(studentSnapshot.getSituationalProfileJson());

        validateStudentCompleteness(studentInterest, studentAptitude, studentRiasec, studentStudy, studentSituational);
        validateCourseCompleteness(courseProfile);

        Map<String, BigDecimal> interestContributions = new HashMap<>();
        BigDecimal interestCompat = calculateDotProduct(studentInterest, courseProfile.getInterestWeights(), interestContributions);

        Map<String, BigDecimal> aptitudeContributions = new HashMap<>();
        BigDecimal aptitudeCompat = calculateDotProduct(studentAptitude, courseProfile.getAptitudeWeights(), aptitudeContributions);

        Map<String, BigDecimal> riasecContributions = new HashMap<>();
        BigDecimal riasecCompat = calculateDotProduct(studentRiasec, courseProfile.getRiasecWeights(), riasecContributions);

        Map<String, BigDecimal> studyPairCompatibilities = new HashMap<>();
        BigDecimal studyCompat = calculateStudyCompatibility(studentStudy, courseProfile.getStudyWeights(), studyPairCompatibilities);

        Map<String, BigDecimal> situationalContributions = new HashMap<>();
        BigDecimal situationalCompat = calculateDotProduct(studentSituational, courseProfile.getSituationalWeights(), situationalContributions);

        BigDecimal courseFit = interestCompat.multiply(WEIGHT_INTEREST)
                .add(aptitudeCompat.multiply(WEIGHT_APTITUDE))
                .add(riasecCompat.multiply(WEIGHT_RIASEC))
                .add(studyCompat.multiply(WEIGHT_STUDY))
                .add(situationalCompat.multiply(WEIGHT_SITUATIONAL))
                .setScale(4, RoundingMode.HALF_UP);

        return CourseFitResult.builder()
                .courseId(courseProfile.getCourse().getId())
                .courseProfileId(courseProfile.getId())
                .courseName(courseProfile.getCourse().getName())
                .courseFit(courseFit)
                .interestCompatibility(interestCompat.setScale(4, RoundingMode.HALF_UP))
                .aptitudeCompatibility(aptitudeCompat.setScale(4, RoundingMode.HALF_UP))
                .riasecCompatibility(riasecCompat.setScale(4, RoundingMode.HALF_UP))
                .studyCompatibility(studyCompat.setScale(4, RoundingMode.HALF_UP))
                .situationalCompatibility(situationalCompat.setScale(4, RoundingMode.HALF_UP))
                .interestContributions(interestContributions)
                .aptitudeContributions(aptitudeContributions)
                .riasecContributions(riasecContributions)
                .studyPairCompatibilities(studyPairCompatibilities)
                .situationalContributions(situationalContributions)
                .build();
    }

    private BigDecimal calculateDotProduct(
            Map<String, BigDecimal> studentScores,
            Map<String, BigDecimal> courseWeights,
            Map<String, BigDecimal> contributionsOut
    ) {
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<String, BigDecimal> entry : courseWeights.entrySet()) {
            String dim = entry.getKey();
            BigDecimal weight = entry.getValue();
            BigDecimal studentScore = studentScores.getOrDefault(dim, BigDecimal.ZERO);
            BigDecimal contrib = studentScore.multiply(weight);
            contributionsOut.put(dim, contrib.setScale(4, RoundingMode.HALF_UP));
            total = total.add(contrib);
        }
        return total;
    }

    private BigDecimal calculateStudyCompatibility(
            Map<String, BigDecimal> studentStudy,
            Map<String, StudyPairWeight> courseStudyWeights,
            Map<String, BigDecimal> pairCompatOut
    ) {
        BigDecimal sum = BigDecimal.ZERO;
        for (String[] pair : STUDY_PAIRS) {
            String left = pair[0];
            String right = pair[1];
            StudyPairWeight cw = courseStudyWeights.get(left);
            BigDecimal courseLeftPct = cw.getLeftWeight().multiply(HUNDRED);
            BigDecimal studentLeft = studentStudy.getOrDefault(left, BigDecimal.ZERO);
            BigDecimal studentRight = studentStudy.getOrDefault(right, BigDecimal.ZERO);
            BigDecimal pairTotal = studentLeft.add(studentRight);
            BigDecimal studentLeftPct = pairTotal.compareTo(BigDecimal.ZERO) > 0
                    ? studentLeft.divide(pairTotal, 6, RoundingMode.HALF_UP).multiply(HUNDRED)
                    : new BigDecimal("50");
            BigDecimal compat = HUNDRED.subtract(studentLeftPct.subtract(courseLeftPct).abs());
            if (compat.compareTo(BigDecimal.ZERO) < 0) compat = BigDecimal.ZERO;
            pairCompatOut.put(left + "/" + right, compat.setScale(4, RoundingMode.HALF_UP));
            sum = sum.add(compat);
        }
        return sum.divide(BigDecimal.valueOf(STUDY_PAIRS.length), 6, RoundingMode.HALF_UP);
    }

    private void validateStudentCompleteness(
            Map<String, BigDecimal> interest,
            Map<String, BigDecimal> aptitude,
            Map<String, BigDecimal> riasec,
            Map<String, BigDecimal> study,
            Map<String, BigDecimal> situational
    ) {
        checkStudentKeys(interest, INTEREST_DIMS, "Interest");
        checkStudentKeys(aptitude, APTITUDE_DIMS, "Aptitude");
        checkStudentKeys(riasec, RIASEC_DIMS, "RIASEC");
        checkStudentKeys(situational, SITUATIONAL_DIMS, "Situational");
        for (String[] pair : STUDY_PAIRS) {
            if (!study.containsKey(pair[0]) || !study.containsKey(pair[1])) {
                throw new IllegalArgumentException("Student Study is missing required pair: " + pair[0] + " / " + pair[1]);
            }
        }
    }

    private void checkStudentKeys(Map<String, BigDecimal> map, List<String> required, String label) {
        for (String key : required) {
            if (!map.containsKey(key)) {
                throw new IllegalArgumentException("Student " + label + " is missing required dimension: " + key);
            }
        }
    }

    private void validateCourseCompleteness(CourseProfile profile) {
        checkCourseWeights(profile.getInterestWeights(), INTEREST_DIMS, "Interest");
        checkCourseWeights(profile.getAptitudeWeights(), APTITUDE_DIMS, "Aptitude");
        checkCourseWeights(profile.getRiasecWeights(), RIASEC_DIMS, "RIASEC");
        checkCourseWeights(profile.getSituationalWeights(), SITUATIONAL_DIMS, "Situational");
        Map<String, StudyPairWeight> sw = profile.getStudyWeights();
        for (String[] pair : STUDY_PAIRS) {
            StudyPairWeight w = sw.get(pair[0]);
            if (w == null || w.getLeftWeight() == null || w.getRightWeight() == null) {
                throw new IllegalArgumentException("Course Study is missing required pair: " + pair[0]);
            }
        }
    }

    private void checkCourseWeights(Map<String, BigDecimal> weights, List<String> required, String label) {
        BigDecimal sum = BigDecimal.ZERO;
        for (String key : required) {
            BigDecimal val = weights.get(key);
            if (val == null || val.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Course " + label + " invalid weight for: " + key);
            }
            sum = sum.add(val);
        }
        if (sum.subtract(BigDecimal.ONE).abs().compareTo(WEIGHT_TOLERANCE) > 0) {
            throw new IllegalArgumentException("Course " + label + " weights must sum to 1.0, got " + sum);
        }
    }
}
