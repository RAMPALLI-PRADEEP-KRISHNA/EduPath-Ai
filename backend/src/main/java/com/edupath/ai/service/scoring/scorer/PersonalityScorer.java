package com.edupath.ai.service.scoring.scorer;

import com.edupath.ai.entity.Question;
import com.edupath.ai.entity.QuestionCategory;
import com.edupath.ai.entity.RiasecCode;
import com.edupath.ai.service.scoring.DimensionScorer;
import com.edupath.ai.service.scoring.model.ParsedAnswer;
import com.edupath.ai.service.scoring.model.ScoringContext;
import com.edupath.ai.service.scoring.model.ScoringOptionMetadata;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Slf4j
@Component
public class PersonalityScorer implements DimensionScorer {

    private static final List<String> CANONICAL_RIASEC = List.of("R", "I", "A", "S", "E", "C");
    private static final int SUFFICIENT_EVIDENCE_THRESHOLD = 3;

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void score(ScoringContext context) {
        Map<String, Double> rawScores = new HashMap<>();
        Map<String, Double> maxPossible = new HashMap<>();
        Map<String, Integer> endorsementCounts = new HashMap<>();
        Map<String, Integer> opportunityCounts = new HashMap<>();

        for (ParsedAnswer parsed : context.getParsedAnswers()) {
            Question q = parsed.getAnswer().getQuestion();
            if (q.getCategory() != QuestionCategory.PERSONALITY && q.getCategory() != QuestionCategory.PERSONALITY_RIASEC) {
                continue;
            }

            // Question-level opportunity counting (at most 1 opportunity per domain per answered question)
            Set<String> questionDomains = new HashSet<>();
            try {
                List<ScoringOptionMetadata> allOptions = mapper.readValue(
                        q.getOptionsJson(), new TypeReference<>() {}
                );
                Map<String, Double> questionMax = new HashMap<>();
                for (ScoringOptionMetadata opt : allOptions) {
                    if (opt.getMappingRaw() != null && !opt.getMappingRaw().isBlank()) {
                        Map<String, Double> optWeights = MappingParser.parseCanonicalRiasecMapping(opt.getMappingRaw());
                        questionDomains.addAll(optWeights.keySet());
                        for (Map.Entry<String, Double> w : optWeights.entrySet()) {
                            questionMax.put(w.getKey(), Math.max(questionMax.getOrDefault(w.getKey(), 0.0), w.getValue()));
                        }
                    }
                }
                for (String d : questionDomains) {
                    opportunityCounts.put(d, opportunityCounts.getOrDefault(d, 0) + 1);
                }
                for (Map.Entry<String, Double> qm : questionMax.entrySet()) {
                    maxPossible.put(qm.getKey(), maxPossible.getOrDefault(qm.getKey(), 0.0) + qm.getValue());
                }
            } catch (Exception e) {
                log.warn("Failed to parse options for personality question {}: {}", q.getId(), e.getMessage());
            }

            ScoringOptionMetadata selected = parsed.getMetadata();
            if (selected != null && selected.getMappingRaw() != null && !selected.getMappingRaw().isBlank()) {
                Map<String, Double> selectedWeights = MappingParser.parseCanonicalRiasecMapping(selected.getMappingRaw());
                for (Map.Entry<String, Double> entry : selectedWeights.entrySet()) {
                    String dom = entry.getKey();
                    rawScores.put(dom, rawScores.getOrDefault(dom, 0.0) + entry.getValue());
                    endorsementCounts.put(dom, endorsementCounts.getOrDefault(dom, 0) + 1);
                }
            }
        }

        Map<String, String> measurementStatus = new HashMap<>();
        List<Map.Entry<String, Double>> ranked = new ArrayList<>();

        for (String dom : CANONICAL_RIASEC) {
            int opp = opportunityCounts.getOrDefault(dom, 0);
            int end = endorsementCounts.getOrDefault(dom, 0);

            if (opp == 0) {
                measurementStatus.put(dom, "UNMEASURED");
                context.getRiasecProfiles().put(dom, BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
                ranked.add(Map.entry(dom, 0.0));
            } else if (end == 0) {
                measurementStatus.put(dom, "MEASURED_ZERO_PREFERENCE");
                context.getRiasecProfiles().put(dom, BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
                ranked.add(Map.entry(dom, 0.0));
            } else {
                measurementStatus.put(dom, end >= SUFFICIENT_EVIDENCE_THRESHOLD ? "SUFFICIENT_EVIDENCE" : "LOW_EVIDENCE");
                double raw = rawScores.getOrDefault(dom, 0.0);
                double max = maxPossible.getOrDefault(dom, 1.0);
                double score = max > 0 ? (raw / max) * 100.0 : 0.0;
                BigDecimal bd = BigDecimal.valueOf(score).setScale(2, RoundingMode.HALF_UP);
                context.getRiasecProfiles().put(dom, bd);
                context.getRiasecScores().put(RiasecCode.valueOf(dom), bd.intValue());
                ranked.add(Map.entry(dom, score));
            }
        }

        ranked.sort((a, b) -> {
            int cmp = Double.compare(b.getValue(), a.getValue());
            return cmp != 0 ? cmp : a.getKey().compareTo(b.getKey());
        });

        String primary = ranked.stream().filter(e -> e.getValue() > 0).map(Map.Entry::getKey).findFirst().orElse(null);
        String secondary = ranked.stream().filter(e -> e.getValue() > 0 && !e.getKey().equals(primary)).map(Map.Entry::getKey).findFirst().orElse(null);

        if (primary != null) {
            context.setPrimaryCode(RiasecCode.valueOf(primary));
            context.getDiagnosticMetrics().put("riasecPrimary", primary);
        }
        if (secondary != null) {
            context.setSecondaryCode(RiasecCode.valueOf(secondary));
            context.getDiagnosticMetrics().put("riasecSecondary", secondary);
        }

        context.getDiagnosticMetrics().put("riasecOpportunityCounts", opportunityCounts);
        context.getDiagnosticMetrics().put("riasecEvidenceCounts", endorsementCounts);
        context.getDiagnosticMetrics().put("riasecMeasurementStatus", measurementStatus);
    }
}
