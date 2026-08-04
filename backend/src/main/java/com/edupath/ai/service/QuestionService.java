package com.edupath.ai.service;

import com.edupath.ai.dto.question.QuestionResponse;

import java.util.List;

public interface QuestionService {

    List<QuestionResponse> getActiveQuestions();
}
