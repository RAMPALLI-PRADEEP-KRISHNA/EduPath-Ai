package com.edupath.ai.service;

import com.edupath.ai.dto.recommendation.RecommendationResponse;

import java.util.List;

public interface RecommendationService {

    List<RecommendationResponse> getRecommendationsBySession(Long sessionId);
}
