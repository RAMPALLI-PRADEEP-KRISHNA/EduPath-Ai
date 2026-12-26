package com.edupath.ai.service.impl;

import com.edupath.ai.dto.dashboard.DashboardResponse;
import com.edupath.ai.dto.mapper.EntityMapper;
import com.edupath.ai.dto.quiz.QuizSessionResponse;
import com.edupath.ai.dto.recommendation.RecommendationResponse;
import com.edupath.ai.dto.student.StudentResponse;
import com.edupath.ai.entity.QuizSession;
import com.edupath.ai.entity.Recommendation;
import com.edupath.ai.entity.Student;
import com.edupath.ai.repository.AnswerRepository;
import com.edupath.ai.repository.FeatureSnapshotRepository;
import com.edupath.ai.repository.QuizSessionRepository;
import com.edupath.ai.repository.RecommendationRepository;
import com.edupath.ai.repository.StudentRepository;
import com.edupath.ai.security.SecurityUtils;
import com.edupath.ai.service.DashboardService;
import com.edupath.ai.service.scoring.V2SessionMetricsHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final StudentRepository studentRepository;
    private final QuizSessionRepository quizSessionRepository;
    private final RecommendationRepository recommendationRepository;
    private final AnswerRepository answerRepository;
    private final FeatureSnapshotRepository featureSnapshotRepository;

    @Override
    @Transactional(readOnly = true)
    public DashboardResponse getDashboard() {

        String email = SecurityUtils.getCurrentUsername();

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        StudentResponse studentResponse =
                EntityMapper.toStudentResponse(student);

        QuizSessionResponse activeSessionResponse = null;
        QuizSessionResponse latestSessionResponse = null;
        List<RecommendationResponse> topRecommendations = Collections.emptyList();

        // 1. Fetch the latest IN_PROGRESS session (Active)
        java.util.Optional<QuizSession> activeOpt = quizSessionRepository.findFirstByStudentAndStatusOrderByStartedAtDesc(student, com.edupath.ai.entity.QuizSessionStatus.IN_PROGRESS);
        if (activeOpt.isPresent()) {
            QuizSession activeSession = activeOpt.get();
            long answeredCount = answerRepository.countByQuizSession(activeSession);
            activeSessionResponse = EntityMapper.toQuizSessionResponse(activeSession, answeredCount);
        }

        // 2. Fetch the latest SCORED session (Completed)
        java.util.Optional<QuizSession> scoredOpt = quizSessionRepository.findFirstByStudentAndStatusOrderByStartedAtDesc(student, com.edupath.ai.entity.QuizSessionStatus.SCORED);
        if (scoredOpt.isPresent()) {
            QuizSession scoredSession = scoredOpt.get();
            long answeredCount = answerRepository.countByQuizSession(scoredSession);
            latestSessionResponse = EntityMapper.toQuizSessionResponse(scoredSession, answeredCount);
            final QuizSessionResponse enrichedRef = latestSessionResponse;
            featureSnapshotRepository.findByQuizSession(scoredSession)
                    .ifPresent(snap -> V2SessionMetricsHelper.enrichFromSnapshotIfNeeded(enrichedRef, snap));

            List<Recommendation> recommendations = recommendationRepository.findByQuizSessionOrderByRankOrderAsc(scoredSession);
            if (!recommendations.isEmpty()) {
                topRecommendations = EntityMapper.toRecommendationResponseList(recommendations);
            }
        }

        return DashboardResponse.builder()
                .student(studentResponse)
                .activeQuizSession(activeSessionResponse)
                .latestQuizSession(latestSessionResponse)
                .topRecommendations(topRecommendations)
                .build();
    }
}
