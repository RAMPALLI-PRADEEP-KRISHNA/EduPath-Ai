package com.edupath.ai.dto.answer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnswerResponse {

    private Long id;
    private Long quizSessionId;
    private Long questionId;
    private Integer selectedOptionIndex;
    private Long responseTimeMs;
    private Boolean isCorrect;
    private LocalDateTime answeredAt;
}
