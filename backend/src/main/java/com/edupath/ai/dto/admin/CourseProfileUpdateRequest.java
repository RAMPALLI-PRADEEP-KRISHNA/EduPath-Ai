package com.edupath.ai.dto.admin;

import com.edupath.ai.entity.course.StudyPairWeight;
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
public class CourseProfileUpdateRequest {
    private Map<String, BigDecimal> interestWeights;
    private Map<String, BigDecimal> aptitudeWeights;
    private Map<String, BigDecimal> riasecWeights;
    private Map<String, StudyPairWeight> studyWeights;
    private Map<String, BigDecimal> situationalWeights;
}
