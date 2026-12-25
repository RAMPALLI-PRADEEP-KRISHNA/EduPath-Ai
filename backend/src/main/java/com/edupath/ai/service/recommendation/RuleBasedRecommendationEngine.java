package com.edupath.ai.service.recommendation;

import com.edupath.ai.entity.*;
import com.edupath.ai.repository.FeatureSnapshotRepository;
import com.edupath.ai.repository.RecommendationRepository;
import com.edupath.ai.repository.RecommendationRuleRepository;
import com.edupath.ai.repository.RuleVersionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RuleBasedRecommendationEngine {

    private final FeatureSnapshotRepository snapshotRepository;
    private final RuleVersionRepository ruleVersionRepository;
    private final RecommendationRuleRepository ruleRepository;
    private final RecommendationRepository recommendationRepository;
    private final com.edupath.ai.repository.RecommendationAuditRepository auditRepository;
    private final ConfidenceCalculator confidenceCalculator;
    private final CareerRankingService careerRankingService;
    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();

    @Transactional
    public List<Recommendation> generateRecommendations(QuizSession session, Student student) {
        log.info("Generating Rule-Based Recommendations for session: {}", session.getId());

        FeatureSnapshot snapshot = snapshotRepository.findByQuizSession(session)
                .orElseThrow(() -> new RuntimeException("FeatureSnapshot not found. Must run Scoring Engine first."));

        RuleVersion activeVersion = ruleVersionRepository.findByIsActiveTrue()
                .orElseThrow(() -> new RuntimeException("No active RuleVersion found in the database."));

        List<RecommendationRule> activeRules = ruleRepository.findByVersion(activeVersion);

        BigDecimal confidenceScore = confidenceCalculator.calculateConfidence(snapshot);

        // V1 Base Logic (Mapping RIASEC to Careers)
        RiasecCode primary = snapshot.getPrimaryRiasec();
        RiasecCode secondary = snapshot.getSecondaryRiasec();
        String primaryName = primary != null ? primary.name() : "UNDECIDED";
        String secondaryName = secondary != null ? secondary.name() : "GENERAL";
        String hollandCode = (primary != null ? primary.name() : "") + (secondary != null ? secondary.name() : "");
        if (hollandCode.isEmpty()) {
            hollandCode = "GENERAL";
        }

        List<Recommendation> recommendations = new ArrayList<>();

        // Generate base recommendations
        Recommendation streamRec = Recommendation.builder()
                .student(student)
                .quizSession(session)
                .recommendationType(RecommendationType.STREAM)
                .title(getStreamTitleForProfile(primary, secondary))
                .code(hollandCode)
                .rankOrder(1)
                .matchScore(BigDecimal.valueOf(95.0)) // Base score
                .rationale("Based on your strong inclination towards " + primaryName + " and " + secondaryName + " domains.")
                .confidenceScore(confidenceScore)
                .ruleVersion(activeVersion)
                .build();
        recommendations.add(streamRec);

        Recommendation careerRec = Recommendation.builder()
                .student(student)
                .quizSession(session)
                .recommendationType(RecommendationType.CAREER)
                .title(getCareerTitleForProfile(primary, secondary))
                .code(hollandCode)
                .rankOrder(2)
                .matchScore(BigDecimal.valueOf(88.5)) // Base score
                .rationale("Your profile indicates a strong fit for environments aligned with " + hollandCode + ".")
                .confidenceScore(confidenceScore)
                .ruleVersion(activeVersion)
                .build();
        recommendations.add(careerRec);

        // Apply dynamic ranking adjustments (Rote Learner, Parent Pressure, etc.)
        for (Recommendation rec : recommendations) {
            careerRankingService.applyRankingRules(rec, snapshot, activeRules);
        }

        // Re-sort based on adjusted match scores
        recommendations.sort((r1, r2) -> r2.getMatchScore().compareTo(r1.getMatchScore()));
        
        // Update rank order after sorting
        for (int i = 0; i < recommendations.size(); i++) {
            recommendations.get(i).setRankOrder(i + 1);
        }

        List<Recommendation> savedRecommendations = recommendationRepository.saveAll(recommendations);

        // Save Immutable Audit Log
        try {
            String jsonPayload = objectMapper.writeValueAsString(savedRecommendations);
            com.edupath.ai.entity.RecommendationAudit audit = com.edupath.ai.entity.RecommendationAudit.builder()
                    .quizSession(session)
                    .snapshot(snapshot)
                    .ruleVersion(activeVersion)
                    .generatedRecommendationsJson(jsonPayload)
                    .build();
            auditRepository.save(audit);
        } catch (Exception e) {
            log.error("Failed to save Recommendation Audit Log for session: {}", session.getId(), e);
        }

        return savedRecommendations;
    }

    private String getStreamTitleForProfile(RiasecCode primary, RiasecCode secondary) {
        if (primary == null && secondary == null) {
            return "General Sciences / Interdisciplinary";
        }
        String code = (primary != null ? primary.name() : "") + (secondary != null ? secondary.name() : "");
        if (code.contains("R") && code.contains("I")) return "Engineering / Technology";
        if (code.contains("A") && code.contains("I")) return "Design / Architecture";
        if (code.contains("S") && code.contains("E")) return "Commerce / Business Studies";
        if (code.contains("S") && code.contains("I")) return "Medical / Sciences";
        if (code.contains("A") && code.contains("S")) return "Humanities / Arts";
        return "General Sciences / Interdisciplinary";
    }

    private String getCareerTitleForProfile(RiasecCode primary, RiasecCode secondary) {
        if (primary == null && secondary == null) {
            return "Consultant / Operations Manager";
        }
        String code = (primary != null ? primary.name() : "") + (secondary != null ? secondary.name() : "");
        if (code.contains("R") && code.contains("I")) return "Software Engineer / Data Scientist";
        if (code.contains("A") && code.contains("I")) return "Product Designer / Architect";
        if (code.contains("S") && code.contains("E")) return "Marketing Manager / HR Executive";
        if (code.contains("S") && code.contains("I")) return "Healthcare Professional";
        if (code.contains("E") && code.contains("C")) return "Financial Analyst / Accountant";
        return "Consultant / Operations Manager";
    }
}
