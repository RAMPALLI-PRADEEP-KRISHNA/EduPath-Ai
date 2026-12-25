package com.edupath.ai.service;

import com.edupath.ai.dto.answer.AnswerResponse;
import com.edupath.ai.dto.answer.SaveAnswersRequest;

import java.util.List;

public interface AnswerService {

    List<AnswerResponse> getAnswers(Long sessionId);

    List<AnswerResponse> saveAnswers(Long sessionId, SaveAnswersRequest request);
}
