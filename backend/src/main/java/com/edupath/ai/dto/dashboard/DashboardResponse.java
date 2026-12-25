package com.edupath.ai.dto.dashboard;

import com.edupath.ai.dto.quiz.QuizSessionResponse;
import com.edupath.ai.dto.recommendation.RecommendationResponse;
import com.edupath.ai.dto.student.StudentResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {

    private StudentResponse student;
    private QuizSessionResponse activeQuizSession;
    private QuizSessionResponse latestQuizSession;
    private List<RecommendationResponse> topRecommendations;
}
