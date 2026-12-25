package com.edupath.ai.service.recommendation.v2.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseRecommendationExplanation {

    private Long courseId;
    private Long courseProfileId;
    private String courseName;
    private BigDecimal courseFit;
    private BigDecimal interestCompatibility;
    private BigDecimal aptitudeCompatibility;
    private BigDecimal riasecCompatibility;
    private BigDecimal studyCompatibility;
    private BigDecimal situationalCompatibility;
    private String matchSummary;
    @Builder.Default
    private List<String> topContributingDimensions = new ArrayList<>();
    @Builder.Default
    private List<ExplanationItem> strengths = new ArrayList<>();
    @Builder.Default
    private List<ExplanationItem> areasToExplore = new ArrayList<>();
    @Builder.Default
    private List<ExplanationItem> insufficientEvidenceAreas = new ArrayList<>();
    @Builder.Default
    private List<String> context = new ArrayList<>();
    @Builder.Default
    private List<String> careerPathways = new ArrayList<>();

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExplanationItem {
        private String dimension;
        private String category;
        private String explanation;
    }
}
