package com.edupath.ai.dto.answer;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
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
public class SaveAnswersRequest {

    @NotEmpty(message = "At least one answer is required")
    @Valid
    private List<AnswerRequest> answers;
}
