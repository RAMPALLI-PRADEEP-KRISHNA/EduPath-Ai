package com.edupath.ai.service.recommendation.v2.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseFitResult {
    private Long courseId;
    private Long courseProfileId;
    private String courseName;
    private BigDecimal courseFit;
    private BigDecimal interestCompatibility;
    private BigDecimal aptitudeCompatibility;
    private BigDecimal riasecCompatibility;
    private BigDecimal studyCompatibility;
    private BigDecimal situationalCompatibility;
    private boolean closeScoreTie;
    private Map<String, BigDecimal> interestContributions;
    private Map<String, BigDecimal> aptitudeContributions;
    private Map<String, BigDecimal> riasecContributions;
    private Map<String, BigDecimal> studyPairCompatibilities;
    private Map<String, BigDecimal> situationalContributions;
}
