package com.edupath.ai.entity.course;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PreviousReviewRecord {
    private ReviewDecision reviewDecision;
    private String primaryReviewerId;
    private String secondaryReviewerId;
    private List<String> evidenceMatrixReferences;
    private String relevanceJustifications;
    private LocalDateTime reviewedAt;
    private LocalDateTime unlockedAt;
    private String unlockedBy;
}
