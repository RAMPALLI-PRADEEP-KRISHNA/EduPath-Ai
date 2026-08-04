package com.edupath.ai.dto.recommendation;

import com.edupath.ai.entity.RecommendationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationResponse {

    private Long id;
    private Long studentId;
    private Long quizSessionId;
    private RecommendationType recommendationType;
    private String title;
    private String code;
    private Integer rankOrder;
    private BigDecimal matchScore;
    private String rationale;
    private BigDecimal confidenceScore;
    private String explanation;
    private String supportingFactors;
    private Long ruleVersionId;
    private LocalDateTime createdAt;
}
