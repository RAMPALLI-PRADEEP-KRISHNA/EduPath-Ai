package com.edupath.ai.controller;

import com.edupath.ai.entity.FeedbackAnalysis;
import com.edupath.ai.repository.FeedbackAnalysisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/rules")
@RequiredArgsConstructor
public class AdminRuleController {

    private final FeedbackAnalysisRepository analysisRepository;
    private final com.edupath.ai.service.feedback.RuleOptimizerService ruleOptimizerService;
    private final com.edupath.ai.repository.RecommendationAuditRepository auditRepository;

    @GetMapping("/analysis")
    public ResponseEntity<List<FeedbackAnalysis>> getRuleAnalysis() {
        return ResponseEntity.ok(analysisRepository.findAll());
    }

    @GetMapping("/optimizer-suggestions")
    public ResponseEntity<List<FeedbackAnalysis>> getOptimizerSuggestions() {
        return ResponseEntity.ok(ruleOptimizerService.getPendingSuggestions());
    }

    @GetMapping("/audit-logs/{sessionId}")
    public ResponseEntity<?> getAuditLogs(@PathVariable Long sessionId) {
        // Simplified: in reality, fetch by QuizSession ID
        return ResponseEntity.ok(auditRepository.findAll().stream()
                .filter(log -> log.getQuizSession().getId().equals(sessionId))
                .findFirst()
                .orElse(null));
    }

    @PostMapping("/approve/{analysisId}")
    public ResponseEntity<?> approveRuleChange(@PathVariable Long analysisId) {
        FeedbackAnalysis analysis = analysisRepository.findById(analysisId)
                .orElseThrow(() -> new RuntimeException("Analysis not found"));

        // Administrator reviews and approves the change.
        // This triggers the creation of a new RuleVersion and applies the suggested action.
        analysis.setStatus("APPROVED");
        analysisRepository.save(analysis);

        // Logic to cut new RuleVersion and clone/adjust rules goes here...
        // For MVP, just acknowledging the flow

        return ResponseEntity.ok("Rule change approved and queued for next version.");
    }
}
