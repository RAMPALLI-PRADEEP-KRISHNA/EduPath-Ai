package com.edupath.ai.service.impl;

import com.edupath.ai.dto.answer.AnswerRequest;
import com.edupath.ai.dto.answer.AnswerResponse;
import com.edupath.ai.dto.answer.SaveAnswersRequest;
import com.edupath.ai.dto.mapper.EntityMapper;
import com.edupath.ai.entity.Answer;
import com.edupath.ai.entity.Question;
import com.edupath.ai.entity.QuestionCategory;
import com.edupath.ai.entity.QuizSession;
import com.edupath.ai.entity.QuizSessionStatus;
import com.edupath.ai.entity.Student;
import com.edupath.ai.exception.ResourceNotFoundException;
import com.edupath.ai.repository.AnswerRepository;
import com.edupath.ai.repository.QuestionRepository;
import com.edupath.ai.repository.QuizSessionRepository;
import com.edupath.ai.repository.StudentRepository;
import com.edupath.ai.security.SecurityUtils;
import com.edupath.ai.service.AnswerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnswerServiceImpl implements AnswerService {

    private final AnswerRepository answerRepository;
    private final QuestionRepository questionRepository;
    private final QuizSessionRepository quizSessionRepository;
    private final StudentRepository studentRepository;

    @Override
    @Transactional(readOnly = true)
    public List<AnswerResponse> getAnswers(Long sessionId) {
        String email = SecurityUtils.getCurrentUsername();

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        QuizSession session = quizSessionRepository.findByIdAndStudent(sessionId, student)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz session not found"));

        return answerRepository.findByQuizSession(session).stream()
                .map(EntityMapper::toAnswerResponse)
                .toList();
    }

    @Override
    @Transactional
    public List<AnswerResponse> saveAnswers(
            Long sessionId,
            SaveAnswersRequest request) {

        String email = SecurityUtils.getCurrentUsername();

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student not found"));

        QuizSession session =
                quizSessionRepository.findByIdAndStudent(sessionId, student)
                        .orElseThrow(() ->
                                new ResourceNotFoundException("Quiz session not found"));

        if (session.getStatus() != QuizSessionStatus.IN_PROGRESS) {
            throw new RuntimeException(
                    "Answers can only be saved for active sessions");
        }

        List<AnswerResponse> responses = new ArrayList<>();

        for (AnswerRequest item : request.getAnswers()) {

            Question question =
                    questionRepository.findById(item.getQuestionId())
                            .orElseThrow(() ->
                                    new RuntimeException(
                                            "Question not found: "
                                                    + item.getQuestionId()));

            Answer answer =
                    answerRepository.findByQuizSessionAndQuestionId(
                                    session,
                                    question.getId())
                            .orElse(
                                    Answer.builder()
                                            .quizSession(session)
                                            .question(question)
                                            .build()
                            );

            answer.setSelectedOptionIndex(item.getSelectedOptionIndex());
            answer.setAnsweredAt(LocalDateTime.now());

            // ── Response time (v3: performance.now() milliseconds from frontend) ──
            if (item.getTimeTakenMs() != null) {
                answer.setResponseTimeMs(item.getTimeTakenMs());
            }

            // ── Correctness flag (only for APTITUDE / MCQ_SINGLE questions) ──
            if (question.getCategory() == QuestionCategory.APTITUDE
                    && question.getCorrectOptionIndex() != null) {
                answer.setIsCorrect(
                        item.getSelectedOptionIndex().equals(question.getCorrectOptionIndex())
                );
                log.debug("Aptitude answer [qId={}, selected={}, correct={}, isCorrect={}]",
                        question.getId(),
                        item.getSelectedOptionIndex(),
                        question.getCorrectOptionIndex(),
                        answer.getIsCorrect());
            } else {
                answer.setIsCorrect(null); // Not applicable for scenario-choice questions
            }

            answer = answerRepository.save(answer);
            responses.add(EntityMapper.toAnswerResponse(answer));
        }

        log.info("Saved {} answer(s) for session [sessionId={}]",
                responses.size(), sessionId);

        return responses;
    }
}
