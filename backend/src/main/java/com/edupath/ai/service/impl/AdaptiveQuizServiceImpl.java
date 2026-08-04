package com.edupath.ai.service.impl;

import com.edupath.ai.dto.mapper.EntityMapper;
import com.edupath.ai.dto.question.QuestionResponse;
import com.edupath.ai.entity.Answer;
import com.edupath.ai.entity.Question;
import com.edupath.ai.entity.QuestionCategory;
import com.edupath.ai.entity.QuizSession;
import com.edupath.ai.repository.AnswerRepository;
import com.edupath.ai.repository.QuestionRepository;
import com.edupath.ai.repository.QuizSessionRepository;
import com.edupath.ai.service.AdaptiveQuizService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdaptiveQuizServiceImpl implements AdaptiveQuizService {

    private final QuizSessionRepository quizSessionRepository;
    private final AnswerRepository answerRepository;
    private final QuestionRepository questionRepository;
    private final Random random = new Random();

    private static final int MAX_QUESTIONS = 60;

    // V3 category limits based on the Final Project Report
    private static final Map<QuestionCategory, Integer> CATEGORY_LIMITS = Map.of(
            QuestionCategory.APTITUDE, 12,
            QuestionCategory.INTEREST, 15,
            QuestionCategory.PERSONALITY_RIASEC, 12,
            QuestionCategory.COMFORT_VS_PERFORMANCE, 10,
            QuestionCategory.SITUATIONAL, 10,
            QuestionCategory.PARENT_PRESSURE, 5
    );

    @Override
    @Transactional(readOnly = true)
    public QuestionResponse getNextQuestion(Long sessionId) {
        QuizSession session = quizSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        List<Answer> recentAnswers = answerRepository.findByQuizSessionOrderByAnsweredAtDesc(session);
        
        if (recentAnswers.size() >= MAX_QUESTIONS) {
            log.info("Session {} completed all {} questions.", sessionId, MAX_QUESTIONS);
            return null;
        }

        Map<QuestionCategory, Integer> counts = getCategoryCounts(recentAnswers);
        QuestionCategory nextCategory = determineNextCategory(counts, recentAnswers);
        
        List<Long> answeredQuestionIds = recentAnswers.stream()
                .map(a -> a.getQuestion().getId())
                .collect(Collectors.toList());

        Optional<Question> nextQuestionOpt = questionRepository
                .findFirstByActiveTrueAndCategoryAndIdNotInOrderByQuestionOrderAsc(
                        nextCategory,
                        answeredQuestionIds.isEmpty() ? List.of(-1L) : answeredQuestionIds
                );
        
        if (nextQuestionOpt.isEmpty()) {
            log.warn("No questions found for category {}, falling back to any unanswered.", nextCategory);
            List<Question> fallback = questionRepository.findByActiveTrueAndIdNotInOrderByQuestionOrderAsc(
                    answeredQuestionIds.isEmpty() ? List.of(-1L) : answeredQuestionIds
            );
            if (fallback.isEmpty()) {
                return null;
            }
            nextQuestionOpt = Optional.of(fallback.get(0));
        }

        return EntityMapper.toQuestionResponse(nextQuestionOpt.get());
    }

    private QuestionCategory determineNextCategory(Map<QuestionCategory, Integer> counts, List<Answer> recentAnswers) {
        List<QuestionCategory> eligible = new ArrayList<>();
        
        for (QuestionCategory category : QuestionCategory.values()) {
            int limit = CATEGORY_LIMITS.getOrDefault(category, 10);
            if (counts.get(category) < limit) {
                long availableInDb = questionRepository.countByActiveTrueAndCategory(category);
                if (counts.get(category) < availableInDb) {
                    eligible.add(category);
                }
            }
        }

        if (eligible.isEmpty()) {
            for (QuestionCategory category : QuestionCategory.values()) {
                long availableInDb = questionRepository.countByActiveTrueAndCategory(category);
                if (counts.get(category) < availableInDb) {
                    eligible.add(category);
                }
            }
        }
        
        if (eligible.isEmpty()) {
            return QuestionCategory.INTEREST;
        }

        QuestionCategory lastCategory = recentAnswers.isEmpty() ? null : recentAnswers.get(0).getQuestion().getCategory();
        List<QuestionCategory> nonStreak = eligible.stream()
                .filter(c -> c != lastCategory)
                .collect(Collectors.toList());

        if (!nonStreak.isEmpty()) {
            return nonStreak.get(random.nextInt(nonStreak.size()));
        }

        return eligible.get(random.nextInt(eligible.size()));
    }

    private Map<QuestionCategory, Integer> getCategoryCounts(List<Answer> answers) {
        Map<QuestionCategory, Integer> counts = new EnumMap<>(QuestionCategory.class);
        for (QuestionCategory category : QuestionCategory.values()) {
            counts.put(category, 0);
        }
        for (Answer ans : answers) {
            QuestionCategory category = ans.getQuestion().getCategory();
            counts.put(category, counts.get(category) + 1);
        }
        return counts;
    }
}
