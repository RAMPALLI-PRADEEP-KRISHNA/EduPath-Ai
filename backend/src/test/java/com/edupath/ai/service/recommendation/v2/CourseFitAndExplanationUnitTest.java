package com.edupath.ai.service.recommendation.v2;

import com.edupath.ai.entity.FeatureSnapshot;
import com.edupath.ai.entity.course.*;
import com.edupath.ai.repository.course.CourseCareerPathwayRepository;
import com.edupath.ai.repository.course.CourseProfileRepository;
import com.edupath.ai.service.recommendation.v2.model.CourseFitResult;
import com.edupath.ai.service.recommendation.v2.model.CourseRecommendationExplanation;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CourseFitAndExplanationUnitTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final List<String> INTEREST_DIMS = List.of(
            "Technology & Computing", "Engineering & Applied Technology", "Science & Research",
            "Health & Life Sciences", "Business & Entrepreneurship", "Finance & Economics",
            "Creative & Design", "Communication & Media", "Social & Human Services",
            "Law, Public Policy & Society", "Data & Analytics", "Practical, Skilled & Applied Work"
    );

    private static final List<String> APTITUDE_DIMS = List.of(
            "Numerical", "Logical", "Pattern", "Analytical", "Verbal"
    );

    private static final List<String> RIASEC_DIMS = List.of("R", "I", "A", "S", "E", "C");

    private static final List<String> SITUATIONAL_DIMS = List.of(
            "Analytical Decision-Making", "Practical Action Orientation",
            "Stakeholder Awareness", "Trade-off & Prioritization"
    );

    private Map<String, Double> fullStudentMap(List<String> dims, Map<String, Double> overrides) {
        Map<String, Double> map = new LinkedHashMap<>();
        for (String d : dims) {
            map.put(d, overrides.getOrDefault(d, 0.0));
        }
        return map;
    }

    private CourseProfile buildProfile(Long courseId, String name) {
        Course course = Course.builder().name(name).category(CourseCategory.Technology).build();
        course.setId(courseId);

        CourseProfile profile = CourseProfile.builder()
                .course(course)
                .version("1.0")
                .status(CourseProfileStatus.ACTIVE)
                .source(CourseProfileSource.EXPERT_BASELINE)
                .build();
        profile.setId(courseId * 10);

        Map<String, BigDecimal> interest = new LinkedHashMap<>();
        for (String d : INTEREST_DIMS) {
            interest.put(d, "Technology & Computing".equals(d) ? BigDecimal.ONE : BigDecimal.ZERO);
        }
        profile.setInterestWeights(interest);

        Map<String, BigDecimal> aptitude = new LinkedHashMap<>();
        for (String d : APTITUDE_DIMS) {
            if ("Numerical".equals(d) || "Logical".equals(d)) {
                aptitude.put(d, new BigDecimal("0.50"));
            } else {
                aptitude.put(d, BigDecimal.ZERO);
            }
        }
        profile.setAptitudeWeights(aptitude);

        Map<String, BigDecimal> riasec = new LinkedHashMap<>();
        for (String d : RIASEC_DIMS) {
            if ("I".equals(d)) riasec.put(d, new BigDecimal("0.60"));
            else if ("R".equals(d)) riasec.put(d, new BigDecimal("0.40"));
            else riasec.put(d, BigDecimal.ZERO);
        }
        profile.setRiasecWeights(riasec);

        Map<String, StudyPairWeight> study = new LinkedHashMap<>();
        study.put("Structured", new StudyPairWeight("Structured", "Flexible", new BigDecimal("0.80"), new BigDecimal("0.20")));
        study.put("Theory", new StudyPairWeight("Theory", "Application", new BigDecimal("0.50"), new BigDecimal("0.50")));
        study.put("Independent", new StudyPairWeight("Independent", "Collaborative", new BigDecimal("0.50"), new BigDecimal("0.50")));
        study.put("Deep Exploration", new StudyPairWeight("Deep Exploration", "Efficient Completion", new BigDecimal("0.50"), new BigDecimal("0.50")));
        study.put("Planned", new StudyPairWeight("Planned", "Adaptive Response", new BigDecimal("0.50"), new BigDecimal("0.50")));
        profile.setStudyWeights(study);

        Map<String, BigDecimal> situational = new LinkedHashMap<>();
        for (String d : SITUATIONAL_DIMS) {
            situational.put(d, "Analytical Decision-Making".equals(d) ? BigDecimal.ONE : BigDecimal.ZERO);
        }
        profile.setSituationalWeights(situational);
        return profile;
    }

    private FeatureSnapshot buildSnapshot() throws Exception {
        Map<String, Double> study = new LinkedHashMap<>();
        study.put("Structured", 70.0);
        study.put("Flexible", 30.0);
        study.put("Theory", 50.0);
        study.put("Application", 50.0);
        study.put("Independent", 50.0);
        study.put("Collaborative", 50.0);
        study.put("Deep Exploration", 50.0);
        study.put("Efficient Completion", 50.0);
        study.put("Planned", 50.0);
        study.put("Adaptive Response", 50.0);

        return FeatureSnapshot.builder()
                .interestProfileJson(objectMapper.writeValueAsString(fullStudentMap(INTEREST_DIMS, Map.of("Technology & Computing", 80.0))))
                .aptitudeDomainsJson(objectMapper.writeValueAsString(fullStudentMap(APTITUDE_DIMS, Map.of("Numerical", 100.0, "Logical", 60.0))))
                .riasecProfileJson(objectMapper.writeValueAsString(fullStudentMap(RIASEC_DIMS, Map.of("I", 100.0, "R", 50.0))))
                .studyProfileJson(objectMapper.writeValueAsString(study))
                .situationalProfileJson(objectMapper.writeValueAsString(fullStudentMap(SITUATIONAL_DIMS, Map.of("Analytical Decision-Making", 90.0))))
                // Deliberately extreme Mental Readiness & External Influence values; must be excluded
                .mentalReadinessJson("{\"HIGH_STRESS\": 100}")
                .externalInfluenceJson("{\"PARENT_PRESSURE\": 100}")
                .build();
    }

    @Test
    void courseFitCalculator_appliesFrozenWeightsAndStudyPairFormulaAndExcludesMrEi() throws Exception {
        CourseProfile profile = buildProfile(1L, "B.Tech CS");
        FeatureSnapshot snapshot = buildSnapshot();

        CourseFitCalculator calculator = new CourseFitCalculator();
        CourseFitResult result = calculator.calculateFit(snapshot, profile);

        // Interest = 80.00
        // Aptitude = 0.5*100 + 0.5*60 = 80.00
        // RIASEC = 0.6*100 + 0.4*50 = 80.00
        // Study pair 1: 100 - |70 - 80| = 90.00; pairs 2..5: 100 - |50 - 50| = 100.00; avg = (90 + 400)/5 = 98.00
        // Situational = 90.00
        // Frozen CourseFit = 0.30*80 + 0.25*80 + 0.20*80 + 0.15*98 + 0.10*90 = 24 + 20 + 16 + 14.7 + 9 = 83.70
        assertEquals(0, new BigDecimal("80.00").compareTo(result.getInterestCompatibility()));
        assertEquals(0, new BigDecimal("80.00").compareTo(result.getAptitudeCompatibility()));
        assertEquals(0, new BigDecimal("80.00").compareTo(result.getRiasecCompatibility()));
        assertEquals(0, new BigDecimal("98.00").compareTo(result.getStudyCompatibility()));
        assertEquals(0, new BigDecimal("90.00").compareTo(result.getSituationalCompatibility()));
        assertEquals(0, new BigDecimal("83.70").compareTo(result.getCourseFit()));
    }

    @Test
    void ranker_limitsToTop5AndBreaksTiesDeterministically() throws Exception {
        CourseProfileRepository repo = mock(CourseProfileRepository.class);
        List<CourseProfile> profiles = new ArrayList<>();
        for (long i = 1; i <= 6; i++) {
            profiles.add(buildProfile(i, "Course " + i));
        }
        when(repo.findByStatus(CourseProfileStatus.ACTIVE)).thenReturn(profiles);

        FeatureSnapshot snapshot = buildSnapshot();

        CourseRecommendationRanker ranker = new CourseRecommendationRanker(repo, new CourseFitCalculator());
        List<CourseFitResult> ranked = ranker.generateRankedRecommendations(snapshot, 5);

        assertEquals(5, ranked.size());
        assertEquals(1L, ranked.get(0).getCourseId());
        assertEquals(5L, ranked.get(4).getCourseId());
        assertTrue(ranked.get(0).isCloseScoreTie());
    }

    @Test
    void explanationService_separatesInsufficientEvidenceAndAvoidsGuaranteeClaims() {
        CourseCareerPathwayRepository pathwayRepo = mock(CourseCareerPathwayRepository.class);
        when(pathwayRepo.findByCourseId(1L)).thenReturn(List.of(
                CourseCareerPathway.builder().pathwayIdentifier("Software Engineer").build()
        ));

        CourseRecommendationExplanationService service = new CourseRecommendationExplanationService(pathwayRepo, objectMapper);
        CourseProfile profile = buildProfile(1L, "B.Tech CS");
        FeatureSnapshot snapshot = FeatureSnapshot.builder()
                .diagnosticMetricsJson("{\"riasecMeasurementStatus\":{\"I\":\"SUFFICIENT_EVIDENCE\",\"E\":\"UNMEASURED\",\"A\":\"LOW_EVIDENCE\"}}")
                .mentalReadinessJson("{\"BALANCED\":1}")
                .externalInfluenceJson("{\"SELF_DRIVEN\":1}")
                .build();

        CourseFitResult fitResult = CourseFitResult.builder()
                .courseId(1L)
                .courseProfileId(10L)
                .courseName("B.Tech CS")
                .courseFit(new BigDecimal("83.70"))
                .interestCompatibility(new BigDecimal("80.00"))
                .aptitudeCompatibility(new BigDecimal("80.00"))
                .riasecCompatibility(new BigDecimal("40.00"))
                .studyCompatibility(new BigDecimal("98.00"))
                .situationalCompatibility(new BigDecimal("90.00"))
                .interestContributions(Map.of("Technology & Computing", new BigDecimal("80.00")))
                .aptitudeContributions(Map.of("Numerical", new BigDecimal("40.00")))
                .riasecContributions(Map.of("I", new BigDecimal("40.00")))
                .studyPairCompatibilities(Map.of("Structured vs Flexible", new BigDecimal("90.00")))
                .situationalContributions(Map.of("Analytical Decision-Making", new BigDecimal("90.00")))
                .build();

        CourseRecommendationExplanation explanation = service.generateExplanation(snapshot, profile, fitResult);

        assertNotNull(explanation.getMatchSummary());
        assertFalse(explanation.getMatchSummary().toLowerCase().contains("chance of success"));
        assertTrue(explanation.getMatchSummary().toLowerCase().contains("not a guarantee"));
        assertEquals(3, explanation.getTopContributingDimensions().size());
        assertEquals(2, explanation.getInsufficientEvidenceAreas().size());
        assertTrue(explanation.getAreasToExplore().stream().anyMatch(i -> "RIASEC".equals(i.getCategory())));
        assertTrue(explanation.getContext().stream().anyMatch(c -> c.contains("Mental Readiness") && c.contains("excluded from CourseFit")));
        assertTrue(explanation.getContext().stream().anyMatch(c -> c.contains("External Influence") && c.contains("excluded from CourseFit")));
        assertEquals(List.of("Software Engineer"), explanation.getCareerPathways());
    }
}
