package com.edupath.ai.dto.quiz;

import com.edupath.ai.entity.QuizSessionStatus;
import com.edupath.ai.entity.RiasecCode;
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
public class QuizSessionResponse {

    private Long id;
    private Long studentId;
    private QuizSessionStatus status;
    private LocalDateTime startedAt;
    private LocalDateTime submittedAt;
    private LocalDateTime scoredAt;
    private BigDecimal scoreR;
    private BigDecimal scoreI;
    private BigDecimal scoreA;
    private BigDecimal scoreS;
    private BigDecimal scoreE;
    private BigDecimal scoreC;
    private RiasecCode primaryCode;
    private RiasecCode secondaryCode;
    private BigDecimal interestScore;
    private BigDecimal aptitudeScore;
    private BigDecimal personalityScore;
    private BigDecimal academicScore;
    private Boolean roteLearningFlag;
    private Boolean inconsistentFlag;
    private com.edupath.ai.entity.CareerClarity careerClarity;
    private Integer careerClarityScore;
    private com.edupath.ai.entity.ParentPressureClassification parentPressureClassification;
    private Long answeredCount;
}
