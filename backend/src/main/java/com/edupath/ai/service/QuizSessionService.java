package com.edupath.ai.service;

import com.edupath.ai.dto.quiz.QuizSessionResponse;

import java.util.List;

public interface QuizSessionService {

    QuizSessionResponse startSession();

    QuizSessionResponse getSession(Long sessionId);

    List<QuizSessionResponse> getSessionHistory();

    QuizSessionResponse submitSession(Long sessionId);

    com.edupath.ai.dto.question.QuestionResponse getNextQuestion(Long sessionId);
}
