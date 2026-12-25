package com.edupath.ai.controller;

import com.edupath.ai.entity.QuizSession;
import com.edupath.ai.entity.Student;
import com.edupath.ai.exception.ResourceNotFoundException;
import com.edupath.ai.repository.QuizSessionRepository;
import com.edupath.ai.repository.StudentRepository;
import com.edupath.ai.security.SecurityUtils;
import com.edupath.ai.service.recommendation.v2.V2RecommendationService;
import com.edupath.ai.service.recommendation.v2.model.V2RecommendationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v2/recommendations")
@RequiredArgsConstructor
public class V2RecommendationController {

    private final V2RecommendationService v2RecommendationService;
    private final QuizSessionRepository quizSessionRepository;
    private final StudentRepository studentRepository;

    @GetMapping("/{sessionId}")
    public ResponseEntity<V2RecommendationResponse> getRecommendations(@PathVariable Long sessionId) {
        String email = SecurityUtils.getCurrentUsername();
        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        QuizSession session = quizSessionRepository.findByIdAndStudent(sessionId, student)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz session not found"));

        return ResponseEntity.ok(v2RecommendationService.inspectRecommendations(session));
    }
}
