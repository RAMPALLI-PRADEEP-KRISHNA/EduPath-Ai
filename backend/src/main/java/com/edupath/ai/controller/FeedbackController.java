package com.edupath.ai.controller;

import com.edupath.ai.entity.FeatureSnapshot;
import com.edupath.ai.entity.QuizSession;
import com.edupath.ai.entity.Student;
import com.edupath.ai.entity.StudentFeedback;
import com.edupath.ai.repository.FeatureSnapshotRepository;
import com.edupath.ai.repository.QuizSessionRepository;
import com.edupath.ai.repository.StudentFeedbackRepository;
import com.edupath.ai.repository.StudentRepository;
import com.edupath.ai.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/feedback")
@RequiredArgsConstructor
public class FeedbackController {

    private final StudentFeedbackRepository feedbackRepository;
    private final QuizSessionRepository quizSessionRepository;
    private final StudentRepository studentRepository;
    private final FeatureSnapshotRepository snapshotRepository;

    public static class FeedbackRequest {
        public String chosenCourse;
        public String actualSelectedCourse;
        public Integer satisfactionRating;
        public Integer recommendationHelpfulness;
        public String feedbackText;
        public String topRecommendationsJson;
    }

    @PostMapping("/submit/{sessionId}")
    public ResponseEntity<?> submitFeedback(@PathVariable Long sessionId, @RequestBody FeedbackRequest request) {
        String email = SecurityUtils.getCurrentUsername();
        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        QuizSession session = quizSessionRepository.findByIdAndStudent(sessionId, student)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        // Duplicate prevention
        long count = feedbackRepository.findAll().stream() // Simplified, should be findByQuizSession
                .filter(f -> f.getQuizSession().getId().equals(sessionId))
                .count();
        if (count > 0) {
            return ResponseEntity.status(409).body("Feedback already submitted for this session.");
        }

        FeatureSnapshot snapshot = snapshotRepository.findByQuizSession(session)
                .orElseThrow(() -> new RuntimeException("Snapshot not found"));

        StudentFeedback feedback = StudentFeedback.builder()
                .student(student)
                .quizSession(session)
                .snapshot(snapshot)
                .chosenCourse(request.chosenCourse)
                .actualSelectedCourse(request.actualSelectedCourse)
                .topRecommendations(request.topRecommendationsJson)
                .satisfactionRating(request.satisfactionRating)
                .recommendationHelpfulness(request.recommendationHelpfulness)
                .feedbackText(request.feedbackText)
                .build();

        feedbackRepository.save(feedback);

        return ResponseEntity.ok().build();
    }
}
