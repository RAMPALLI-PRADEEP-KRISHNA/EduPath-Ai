package com.edupath.ai.controller;

import com.edupath.ai.dto.recommendation.RecommendationResponse;
import com.edupath.ai.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/recommendations")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;

    @GetMapping("/{sessionId}")
    public ResponseEntity<List<RecommendationResponse>> getRecommendationsBySession(
            @PathVariable Long sessionId) {

        List<RecommendationResponse> recommendations =
                recommendationService.getRecommendationsBySession(sessionId);

        return ResponseEntity.ok(recommendations);
    }
}
