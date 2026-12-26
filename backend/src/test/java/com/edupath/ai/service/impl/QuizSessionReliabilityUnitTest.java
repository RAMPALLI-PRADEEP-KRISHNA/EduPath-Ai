package com.edupath.ai.service.impl;

import com.edupath.ai.dto.quiz.QuizSessionResponse;
import com.edupath.ai.entity.QuizSession;
import com.edupath.ai.entity.QuizSessionStatus;
import com.edupath.ai.entity.Student;
import com.edupath.ai.event.QuizSubmittedEvent;
import com.edupath.ai.repository.AnswerRepository;
import com.edupath.ai.repository.FeatureSnapshotRepository;
import com.edupath.ai.repository.QuizSessionRepository;
import com.edupath.ai.repository.StudentRepository;
import com.edupath.ai.service.AdaptiveQuizService;
import com.edupath.ai.service.recommendation.RuleBasedRecommendationEngine;
import com.edupath.ai.service.scoring.ScoringEngineService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class QuizSessionReliabilityUnitTest {

    @AfterEach
    void clearSecurity() {
        SecurityContextHolder.clearContext();
    }

    private void mockAuthenticatedStudent(String email) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(email, null, List.of())
        );
    }

    @Test
    void submitSession_rejectsDuplicateSubmissionAndPublishesEventOnce() {
        mockAuthenticatedStudent("student@example.com");

        QuizSessionRepository sessionRepo = mock(QuizSessionRepository.class);
        StudentRepository studentRepo = mock(StudentRepository.class);
        AnswerRepository answerRepo = mock(AnswerRepository.class);
        FeatureSnapshotRepository snapshotRepo = mock(FeatureSnapshotRepository.class);
        AdaptiveQuizService adaptiveService = mock(AdaptiveQuizService.class);
        ScoringEngineService scoringService = mock(ScoringEngineService.class);
        RuleBasedRecommendationEngine recEngine = mock(RuleBasedRecommendationEngine.class);
        ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);

        Student student = Student.builder().email("student@example.com").fullName("Test").passwordHash("hash").currentClass(12).board("CBSE").state("MH").build();
        student.setId(1L);
        when(studentRepo.findByEmail("student@example.com")).thenReturn(Optional.of(student));

        QuizSession activeSession = QuizSession.builder()
                .student(student)
                .status(QuizSessionStatus.IN_PROGRESS)
                .startedAt(LocalDateTime.now())
                .build();
        activeSession.setId(100L);

        when(sessionRepo.findByIdAndStudentForUpdate(100L, student)).thenReturn(Optional.of(activeSession));
        when(sessionRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(answerRepo.countByQuizSession(activeSession)).thenReturn(63L);

        QuizSessionServiceImpl service = new QuizSessionServiceImpl(
                sessionRepo, studentRepo, answerRepo, snapshotRepo, adaptiveService, scoringService, recEngine, publisher
        );

        QuizSessionResponse resp = service.submitSession(100L);
        assertEquals(QuizSessionStatus.SUBMITTED, resp.getStatus());
        verify(scoringService, times(1)).scoreSession(activeSession);
        verify(recEngine, times(1)).generateRecommendations(activeSession, student);
        verify(publisher, times(1)).publishEvent(any(QuizSubmittedEvent.class));

        // Second submission on already SUBMITTED session must throw IllegalStateException
        assertThrows(IllegalStateException.class, () -> service.submitSession(100L));
    }

    @Test
    void getSessionHistory_usesBatchedAnswerCounts() {
        mockAuthenticatedStudent("student@example.com");

        QuizSessionRepository sessionRepo = mock(QuizSessionRepository.class);
        StudentRepository studentRepo = mock(StudentRepository.class);
        AnswerRepository answerRepo = mock(AnswerRepository.class);

        Student student = Student.builder().email("student@example.com").fullName("Test").passwordHash("hash").currentClass(12).board("CBSE").state("MH").build();
        student.setId(1L);
        when(studentRepo.findByEmail("student@example.com")).thenReturn(Optional.of(student));

        QuizSession s1 = QuizSession.builder().student(student).status(QuizSessionStatus.SUBMITTED).startedAt(LocalDateTime.now()).build();
        s1.setId(10L);
        QuizSession s2 = QuizSession.builder().student(student).status(QuizSessionStatus.IN_PROGRESS).startedAt(LocalDateTime.now()).build();
        s2.setId(11L);

        when(sessionRepo.findByStudentOrderByStartedAtDesc(student)).thenReturn(List.of(s1, s2));
        when(answerRepo.countAnswersByQuizSessions(List.of(s1, s2))).thenReturn(List.of(
                new Object[]{10L, 63L},
                new Object[]{11L, 12L}
        ));

        QuizSessionServiceImpl service = new QuizSessionServiceImpl(
                sessionRepo, studentRepo, answerRepo, mock(FeatureSnapshotRepository.class),
                mock(AdaptiveQuizService.class), mock(ScoringEngineService.class),
                mock(RuleBasedRecommendationEngine.class), mock(ApplicationEventPublisher.class)
        );

        List<QuizSessionResponse> history = service.getSessionHistory();
        assertEquals(2, history.size());
        assertEquals(63L, history.get(0).getAnsweredCount());
        assertEquals(12L, history.get(1).getAnsweredCount());
        verify(answerRepo, never()).countByQuizSession(any());
        verify(answerRepo, times(1)).countAnswersByQuizSessions(anyList());
    }
}
