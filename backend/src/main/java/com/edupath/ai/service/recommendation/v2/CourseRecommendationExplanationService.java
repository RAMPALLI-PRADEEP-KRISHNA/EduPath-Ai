package com.edupath.ai.service.recommendation.v2;

import com.edupath.ai.entity.FeatureSnapshot;
import com.edupath.ai.entity.course.CourseCareerPathway;
import com.edupath.ai.entity.course.CourseProfile;
import com.edupath.ai.repository.course.CourseCareerPathwayRepository;
import com.edupath.ai.service.recommendation.v2.model.CourseFitResult;
import com.edupath.ai.service.recommendation.v2.model.CourseRecommendationExplanation;
import com.edupath.ai.service.recommendation.v2.model.CourseRecommendationExplanation.ExplanationItem;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class CourseRecommendationExplanationService {

    private final CourseCareerPathwayRepository pathwayRepository;
    private final ObjectMapper objectMapper;

    public CourseRecommendationExplanation generateExplanation(
            FeatureSnapshot snapshot,
            CourseProfile courseProfile,
            CourseFitResult fitResult
    ) {
        List<String> pathways = pathwayRepository.findByCourseId(courseProfile.getCourse().getId())
                .stream()
                .map(CourseCareerPathway::getPathwayIdentifier)
                .toList();

        List<ExplanationItem> strengths = new ArrayList<>();
        List<ExplanationItem> areasToExplore = new ArrayList<>();
        List<ExplanationItem> insufficientEvidenceAreas = new ArrayList<>();

        Map<String, String> riasecStatus = extractRiasecMeasurementStatus(snapshot);

        evaluateCategory("Interest", fitResult.getInterestCompatibility(), fitResult.getInterestContributions(), strengths, areasToExplore);
        evaluateCategory("Aptitude", fitResult.getAptitudeCompatibility(), fitResult.getAptitudeContributions(), strengths, areasToExplore);
        evaluateRiasec(fitResult.getRiasecCompatibility(), fitResult.getRiasecContributions(), riasecStatus, strengths, areasToExplore, insufficientEvidenceAreas);
        evaluateCategory("Study Style", fitResult.getStudyCompatibility(), fitResult.getStudyPairCompatibilities(), strengths, areasToExplore);
        evaluateCategory("Situational", fitResult.getSituationalCompatibility(), fitResult.getSituationalContributions(), strengths, areasToExplore);

        List<String> topContributors = buildTopContributingDimensions(fitResult);
        String matchSummary = String.format(
                "Overall CourseFit of %s%% reflects deterministic alignment across Interest (%s%%), Aptitude (%s%%), RIASEC (%s%%), Study Style (%s%%), and Situational (%s%%). This compatibility score is an exploratory indicator, not a guarantee or probability of academic or career success.",
                fitResult.getCourseFit().setScale(1, RoundingMode.HALF_UP),
                fitResult.getInterestCompatibility().setScale(1, RoundingMode.HALF_UP),
                fitResult.getAptitudeCompatibility().setScale(1, RoundingMode.HALF_UP),
                fitResult.getRiasecCompatibility().setScale(1, RoundingMode.HALF_UP),
                fitResult.getStudyCompatibility().setScale(1, RoundingMode.HALF_UP),
                fitResult.getSituationalCompatibility().setScale(1, RoundingMode.HALF_UP)
        );

        List<String> context = buildDiagnosticContext(snapshot, fitResult);

        return CourseRecommendationExplanation.builder()
                .courseId(courseProfile.getCourse().getId())
                .courseProfileId(courseProfile.getId())
                .courseName(courseProfile.getCourse().getName())
                .courseFit(fitResult.getCourseFit())
                .interestCompatibility(fitResult.getInterestCompatibility())
                .aptitudeCompatibility(fitResult.getAptitudeCompatibility())
                .riasecCompatibility(fitResult.getRiasecCompatibility())
                .studyCompatibility(fitResult.getStudyCompatibility())
                .situationalCompatibility(fitResult.getSituationalCompatibility())
                .matchSummary(matchSummary)
                .topContributingDimensions(topContributors)
                .strengths(strengths)
                .areasToExplore(areasToExplore)
                .insufficientEvidenceAreas(insufficientEvidenceAreas)
                .context(context)
                .careerPathways(pathways)
                .build();
    }

    private void evaluateCategory(
            String category,
            BigDecimal compat,
            Map<String, BigDecimal> contributions,
            List<ExplanationItem> strengths,
            List<ExplanationItem> areasToExplore
    ) {
        if (compat == null) return;
        String topDim = contributions != null && !contributions.isEmpty()
                ? contributions.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(category)
                : category;

        if (compat.compareTo(new BigDecimal("65")) >= 0) {
            strengths.add(ExplanationItem.builder()
                    .dimension(topDim)
                    .category(category)
                    .explanation(String.format("%s compatibility is %s%%, showing strong alignment with %s.", category, compat.setScale(1, RoundingMode.HALF_UP), topDim))
                    .build());
        } else if (compat.compareTo(new BigDecimal("50")) < 0) {
            areasToExplore.add(ExplanationItem.builder()
                    .dimension(topDim)
                    .category(category)
                    .explanation(String.format("%s compatibility is %s%%, indicating a compatibility gap relative to course expectations.", category, compat.setScale(1, RoundingMode.HALF_UP)))
                    .build());
        }
    }

    private void evaluateRiasec(
            BigDecimal compat,
            Map<String, BigDecimal> contributions,
            Map<String, String> riasecStatus,
            List<ExplanationItem> strengths,
            List<ExplanationItem> areasToExplore,
            List<ExplanationItem> insufficientEvidence
    ) {
        for (Map.Entry<String, String> e : riasecStatus.entrySet()) {
            String status = e.getValue();
            if ("UNMEASURED".equals(status) || "LOW_EVIDENCE".equals(status)) {
                insufficientEvidence.add(ExplanationItem.builder()
                        .dimension("RIASEC " + e.getKey())
                        .category("RIASEC")
                        .explanation("Insufficient endorsement evidence (" + status + ") in assessment responses; not treated as a weakness.")
                        .build());
            }
        }
        evaluateCategory("RIASEC", compat, contributions, strengths, areasToExplore);
    }

    private List<String> buildTopContributingDimensions(CourseFitResult fitResult) {
        List<Map.Entry<String, BigDecimal>> dims = new ArrayList<>();
        dims.add(Map.entry("Interest", fitResult.getInterestCompatibility()));
        dims.add(Map.entry("Aptitude", fitResult.getAptitudeCompatibility()));
        dims.add(Map.entry("RIASEC", fitResult.getRiasecCompatibility()));
        dims.add(Map.entry("Study Style", fitResult.getStudyCompatibility()));
        dims.add(Map.entry("Situational", fitResult.getSituationalCompatibility()));
        dims.sort((a, b) -> b.getValue().compareTo(a.getValue()));
        return dims.stream().limit(3).map(Map.Entry::getKey).toList();
    }

    private Map<String, String> extractRiasecMeasurementStatus(FeatureSnapshot snapshot) {
        if (snapshot.getDiagnosticMetricsJson() == null || snapshot.getDiagnosticMetricsJson().isBlank()) {
            return Collections.emptyMap();
        }
        try {
            Map<String, Object> metrics = objectMapper.readValue(snapshot.getDiagnosticMetricsJson(), new TypeReference<>() {});
            Object raw = metrics.get("riasecMeasurementStatus");
            if (raw instanceof Map<?, ?> m) {
                Map<String, String> out = new LinkedHashMap<>();
                for (Map.Entry<?, ?> entry : m.entrySet()) {
                    if (entry.getKey() != null && entry.getValue() != null) {
                        out.put(entry.getKey().toString(), entry.getValue().toString());
                    }
                }
                return out;
            }
        } catch (Exception e) {
            log.debug("Could not parse diagnosticMetricsJson", e);
        }
        return Collections.emptyMap();
    }

    private List<String> buildDiagnosticContext(FeatureSnapshot snapshot, CourseFitResult fitResult) {
        List<String> context = new ArrayList<>();
        if (fitResult.isCloseScoreTie()) {
            context.add("Close-score tie: adjacent ranked courses differ by <= 1.0 CourseFit point.");
        }
        addJsonContext(snapshot.getMentalReadinessJson(), "Mental Readiness", context);
        addJsonContext(snapshot.getExternalInfluenceJson(), "External Influence", context);
        return context;
    }

    private void addJsonContext(String json, String label, List<String> out) {
        if (json == null || json.isBlank()) return;
        try {
            Map<String, Object> map = objectMapper.readValue(json, new TypeReference<>() {});
            if (!map.isEmpty()) {
                out.add(label + " (diagnostic context only, excluded from CourseFit): " + map);
            }
        } catch (Exception ignored) {
        }
    }
}
