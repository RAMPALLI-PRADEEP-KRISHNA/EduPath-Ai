package com.edupath.ai.service.recommendation.v2.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class V2RecommendationResponse {
    private String assessmentVersion;
    private String scoringVersion;
    private List<CourseRecommendationExplanation> recommendations;
}
