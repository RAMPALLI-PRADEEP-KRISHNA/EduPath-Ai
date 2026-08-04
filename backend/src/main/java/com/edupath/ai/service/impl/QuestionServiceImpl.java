package com.edupath.ai.service.impl;

import com.edupath.ai.dto.mapper.EntityMapper;
import com.edupath.ai.dto.question.QuestionResponse;
import com.edupath.ai.entity.Question;
import com.edupath.ai.repository.QuestionRepository;
import com.edupath.ai.service.QuestionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionServiceImpl implements QuestionService {

    private final QuestionRepository questionRepository;

    @Override
    @Transactional(readOnly = true)
    public List<QuestionResponse> getActiveQuestions() {

        List<Question> questions =
                questionRepository.findByActiveTrueOrderByQuestionOrderAsc();

        return EntityMapper.toQuestionResponseList(questions);
    }
}
