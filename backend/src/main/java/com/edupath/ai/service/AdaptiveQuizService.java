package com.edupath.ai.service;

import com.edupath.ai.dto.question.QuestionResponse;

public interface AdaptiveQuizService {
    QuestionResponse getNextQuestion(Long sessionId);
}
