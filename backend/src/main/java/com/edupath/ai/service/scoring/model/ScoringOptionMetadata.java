package com.edupath.ai.service.scoring.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ScoringOptionMetadata {
    private Integer optionIndex;
    private String optionText;
    private String mappingRaw;
    private String primaryInterestDomain;
    private String secondaryInterestDomain;
    private String evidenceLevel;
    private String diagnosticRiasecCrossCheck;
    private String primaryRiasecDimension;
    private String secondaryRiasecDimension;
    private String riasecCrossCheck;
    private Integer roteRiskSignal;
}
