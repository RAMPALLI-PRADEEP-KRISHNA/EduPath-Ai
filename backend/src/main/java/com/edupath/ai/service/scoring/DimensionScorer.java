package com.edupath.ai.service.scoring;

import com.edupath.ai.service.scoring.model.ScoringContext;

public interface DimensionScorer {
    void score(ScoringContext context);
}
