package com.edupath.ai.dto.question;

import com.edupath.ai.entity.QuestionCategory;
import com.edupath.ai.entity.QuestionDifficulty;
import com.edupath.ai.entity.QuestionType;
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
public class QuestionResponse {

    private Long id;
    private String questionIdCode;
    private String questionText;
    private Integer questionOrder;
    private QuestionType questionType;
    private QuestionCategory category;
    private com.edupath.ai.entity.RiasecCode riasecCode;

    /** TRUE for APTITUDE questions — frontend must activate the timer. */
    private Boolean timingEnabled;

    /** Expected seconds from v3 bank; used by the frontend to show a countdown. */
    private Integer expectedReasoningSeconds;

    private QuestionDifficulty difficulty;
    private String aptitudeDomain;

    private List<QuestionOptionDto> options;
}
