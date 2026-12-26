package com.edupath.ai.service.impl;

import com.edupath.ai.dto.mapper.EntityMapper;
import com.edupath.ai.dto.quiz.QuizSessionResponse;
import com.edupath.ai.entity.QuizSession;
import com.edupath.ai.entity.QuizSessionStatus;
import com.edupath.ai.entity.Student;
import com.edupath.ai.event.QuizSubmittedEvent;
import com.edupath.ai.exception.ResourceNotFoundException;
import com.edupath.ai.repository.AnswerRepository;
import com.edupath.ai.repository.FeatureSnapshotRepository;
import com.edupath.ai.repository.QuizSessionRepository;
import com.edupath.ai.repository.StudentRepository;
import com.edupath.ai.security.SecurityUtils;
import com.edupath.ai.service.QuizSessionService;
import com.edupath.ai.service.scoring.V2SessionMetricsHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class QuizSessionServiceImpl implements QuizSessionService {

    private final QuizSessionRepository quizSessionRepository;
    private final StudentRepository studentRepository;
    private final AnswerRepository answerRepository;
    private final FeatureSnapshotRepository featureSnapshotRepository;
    private final com.edupath.ai.service.AdaptiveQuizService adaptiveQuizService;
    private final com.edupath.ai.service.scoring.ScoringEngineService scoringEngineService;
    private final com.edupath.ai.service.recommendation.RuleBasedRecommendationEngine ruleBasedRecommendationEngine;
    private final ApplicationEventPublisher eventPublisher;

    private Student getCurrentStudent() {
        String email = SecurityUtils.getCurrentUsername();
        return studentRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
    }

    @Override
    @Transactional
    public QuizSessionResponse startSession() {

        Student student = getCurrentStudent();

        QuizSession session = QuizSession.builder()
                .student(student)
                .status(QuizSessionStatus.IN_PROGRESS)
                .startedAt(LocalDateTime.now())
                .build();

        session = quizSessionRepository.save(session);

        log.info("Quiz session started [sessionId={}, studentId={}]", session.getId(), student.getId());

        return EntityMapper.toQuizSessionResponse(session, 0L);
    }

    @Override
    @Transactional(readOnly = true)
    public QuizSessionResponse getSession(Long sessionId) {

        Student student = getCurrentStudent();

        QuizSession session =
                quizSessionRepository.findByIdAndStudent(sessionId, student)
                        .orElseThrow(() ->
                                new ResourceNotFoundException("Quiz session not found"));

        long answeredCount = answerRepository.countByQuizSession(session);
        QuizSessionResponse response = EntityMapper.toQuizSessionResponse(session, answeredCount);
        featureSnapshotRepository.findByQuizSession(session)
                .ifPresent(snap -> V2SessionMetricsHelper.enrichFromSnapshotIfNeeded(response, snap));

        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuizSessionResponse> getSessionHistory() {

        Student student = getCurrentStudent();
        List<QuizSession> sessions = quizSessionRepository.findByStudentOrderByStartedAtDesc(student);
        if (sessions.isEmpty()) {
            return List.of();
        }

        Map<Long, Long> countsBySessionId = new HashMap<>();
        for (Object[] row : answerRepository.countAnswersByQuizSessions(sessions)) {
            Long sid = (Long) row[0];
            Long cnt = (Long) row[1];
            countsBySessionId.put(sid, cnt);
        }

        return sessions.stream()
                .map(session -> EntityMapper.toQuizSessionResponse(
                        session,
                        countsBySessionId.getOrDefault(session.getId(), 0L)
                ))
                .toList();
    }

    @Override
    @Transactional
    public QuizSessionResponse submitSession(Long sessionId) {

        Student student = getCurrentStudent();

        QuizSession session =
                quizSessionRepository.findByIdAndStudentForUpdate(sessionId, student)
                        .orElseThrow(() ->
                                new ResourceNotFoundException("Quiz session not found"));

        if (session.getStatus() != QuizSessionStatus.IN_PROGRESS) {
            throw new IllegalStateException("Quiz session has already been submitted");
        }

        session.setStatus(QuizSessionStatus.SUBMITTED);
        session.setSubmittedAt(LocalDateTime.now());
        session = quizSessionRepository.save(session);

        scoringEngineService.scoreSession(session);
        ruleBasedRecommendationEngine.generateRecommendations(session, student);
        eventPublisher.publishEvent(new QuizSubmittedEvent(this, session.getId()));

        long answeredCount = answerRepository.countByQuizSession(session);

        log.info("Quiz session submitted [sessionId={}, answers={}]", session.getId(), answeredCount);

        return EntityMapper.toQuizSessionResponse(session, answeredCount);
    }

    @Override
    @Transactional(readOnly = true)
    public com.edupath.ai.dto.question.QuestionResponse getNextQuestion(Long sessionId) {

        Student student = getCurrentStudent();

        QuizSession session =
                quizSessionRepository.findByIdAndStudent(sessionId, student)
                        .orElseThrow(() ->
                                new ResourceNotFoundException("Quiz session not found"));

        return adaptiveQuizService.getNextQuestion(session.getId());
    }
}

