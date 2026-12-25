package com.edupath.ai.dto.admin;

import com.edupath.ai.entity.course.ReviewDecision;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class CourseProfileReviewRequest {
    @NotEmpty(message = "Review evidence is required")
    private List<String> evidenceMatrixReferences;

    @NotBlank(message = "Review rationale is required")
    private String relevanceJustifications;

    @NotNull(message = "Review decision is required")
    private ReviewDecision decision;
}
