package com.edupath.ai.dto.answer;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnswerRequest {

    @NotNull(message = "Question ID is required")
    private Long questionId;

    @NotNull(message = "Selected option index is required")
    @Min(value = 0, message = "Selected option index must be zero or greater")
    private Integer selectedOptionIndex;

    /**
     * Time taken in milliseconds (from performance.now() in the frontend).
     * Required for APTITUDE questions; optional (null) for all others.
     */
    private Long timeTakenMs;
}
