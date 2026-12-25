package com.edupath.ai.service.impl;

import com.edupath.ai.dto.mapper.EntityMapper;
import com.edupath.ai.dto.recommendation.RecommendationResponse;
import com.edupath.ai.entity.QuizSession;
import com.edupath.ai.entity.Recommendation;
import com.edupath.ai.entity.Student;
import com.edupath.ai.exception.ResourceNotFoundException;
import com.edupath.ai.repository.QuizSessionRepository;
import com.edupath.ai.repository.RecommendationRepository;
import com.edupath.ai.repository.StudentRepository;
import com.edupath.ai.security.SecurityUtils;
import com.edupath.ai.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendationServiceImpl implements RecommendationService {

    private final RecommendationRepository recommendationRepository;
    private final QuizSessionRepository quizSessionRepository;
    private final StudentRepository studentRepository;

    @Override
    @Transactional(readOnly = true)
    public List<RecommendationResponse> getRecommendationsBySession(Long sessionId) {

        String email = SecurityUtils.getCurrentUsername();

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        QuizSession session = quizSessionRepository.findByIdAndStudent(sessionId, student)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz session not found"));

        List<Recommendation> recommendations = recommendationRepository.findByQuizSessionOrderByRankOrderAsc(session);

        return EntityMapper.toRecommendationResponseList(recommendations);
    }
}
