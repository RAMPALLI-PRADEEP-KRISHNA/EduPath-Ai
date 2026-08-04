package com.edupath.ai.service.impl;

import com.edupath.ai.dto.mapper.EntityMapper;
import com.edupath.ai.dto.quiz.QuizSessionResponse;
import com.edupath.ai.entity.QuizSession;
import com.edupath.ai.entity.QuizSessionStatus;
import com.edupath.ai.entity.Student;
import com.edupath.ai.repository.AnswerRepository;
import com.edupath.ai.repository.QuizSessionRepository;
import com.edupath.ai.repository.StudentRepository;
import com.edupath.ai.security.SecurityUtils;
import com.edupath.ai.service.QuizSessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class QuizSessionServiceImpl implements QuizSessionService {

    private final QuizSessionRepository quizSessionRepository;
    private final StudentRepository studentRepository;
    private final AnswerRepository answerRepository;
    private final com.edupath.ai.service.AdaptiveQuizService adaptiveQuizService;
    private final com.edupath.ai.service.scoring.ScoringEngineService scoringEngineService;
    private final com.edupath.ai.service.recommendation.RuleBasedRecommendationEngine ruleBasedRecommendationEngine;

    private Student getCurrentStudent() {
        String email = SecurityUtils.getCurrentUsername();
        return studentRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Student not found"));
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
                                new RuntimeException("Quiz session not found"));

        long answeredCount = answerRepository.countByQuizSession(session);

        return EntityMapper.toQuizSessionResponse(session, answeredCount);
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuizSessionResponse> getSessionHistory() {

        Student student = getCurrentStudent();

        return quizSessionRepository
                .findByStudentOrderByStartedAtDesc(student)
                .stream()
                .map(session ->
                        EntityMapper.toQuizSessionResponse(
                                session,
                                answerRepository.countByQuizSession(session)
                        ))
                .toList();
    }

    @Override
    @Transactional
    public QuizSessionResponse submitSession(Long sessionId) {

        Student student = getCurrentStudent();

        QuizSession session =
                quizSessionRepository.findByIdAndStudent(sessionId, student)
                        .orElseThrow(() ->
                                new RuntimeException("Quiz session not found"));

        session.setStatus(QuizSessionStatus.SUBMITTED);
        session.setSubmittedAt(LocalDateTime.now());
        session = quizSessionRepository.save(session);

        scoringEngineService.scoreSession(session);
        ruleBasedRecommendationEngine.generateRecommendations(session, student);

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
                                new RuntimeException("Quiz session not found"));

        return adaptiveQuizService.getNextQuestion(session.getId());
    }
}

