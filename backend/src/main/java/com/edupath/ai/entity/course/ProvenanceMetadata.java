package com.edupath.ai.entity.course;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProvenanceMetadata {
    private String primaryReviewerId;
    private String secondaryReviewerId;
    @Builder.Default
    private List<String> evidenceMatrixReferences = new ArrayList<>();
    private String relevanceJustifications;
    private LocalDateTime reviewedAt;
    private LocalDateTime validatedAt;
    private ReviewDecision reviewDecision;
    private String archivedBy;
    private LocalDateTime archivedAt;
    @Builder.Default
    private List<PreviousReviewRecord> previousReviews = new ArrayList<>();
}
