package com.edupath.ai.service.scoring.model;

import com.edupath.ai.entity.Answer;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ParsedAnswer {
    private final Answer answer;
    private final ScoringOptionMetadata metadata;
}
