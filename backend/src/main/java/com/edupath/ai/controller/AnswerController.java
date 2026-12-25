package com.edupath.ai.controller;

import com.edupath.ai.dto.answer.AnswerResponse;
import com.edupath.ai.dto.answer.SaveAnswersRequest;
import com.edupath.ai.service.AnswerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/quiz-sessions")
@RequiredArgsConstructor
public class AnswerController {

    private final AnswerService answerService;

    @GetMapping("/{sessionId}/answers")
    public List<AnswerResponse> getAnswers(@PathVariable Long sessionId) {
        return answerService.getAnswers(sessionId);
    }

    @PostMapping("/{sessionId}/answers")
    public List<AnswerResponse> saveAnswers(
            @PathVariable Long sessionId,
            @Valid @RequestBody SaveAnswersRequest request) {

        return answerService.saveAnswers(
                sessionId,
                request
        );
    }
}
