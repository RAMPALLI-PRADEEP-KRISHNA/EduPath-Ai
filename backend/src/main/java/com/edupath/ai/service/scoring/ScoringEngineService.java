package com.edupath.ai.service.scoring;

import com.edupath.ai.entity.QuizSession;

public interface ScoringEngineService {
    void scoreSession(QuizSession session);
}
