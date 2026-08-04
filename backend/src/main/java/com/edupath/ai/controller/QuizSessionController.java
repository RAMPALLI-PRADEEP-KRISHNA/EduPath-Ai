package com.edupath.ai.controller;

import com.edupath.ai.dto.quiz.QuizSessionResponse;
import com.edupath.ai.service.QuizSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/quiz-sessions")
@RequiredArgsConstructor
public class QuizSessionController {

    private final QuizSessionService quizSessionService;

    @PostMapping
    public QuizSessionResponse startSession() {
        return quizSessionService.startSession();
    }

    @GetMapping("/{id}")
    public QuizSessionResponse getSession(
            @PathVariable Long id) {

        return quizSessionService.getSession(id);
    }

    @GetMapping
    public List<QuizSessionResponse> getHistory() {
        return quizSessionService.getSessionHistory();
    }

    @PostMapping("/{id}/submit")
    public QuizSessionResponse submitSession(
            @PathVariable Long id) {

        return quizSessionService.submitSession(id);
    }

    @GetMapping("/{id}/next-question")
    public com.edupath.ai.dto.question.QuestionResponse getNextQuestion(
            @PathVariable Long id) {

        return quizSessionService.getNextQuestion(id);
    }
}
