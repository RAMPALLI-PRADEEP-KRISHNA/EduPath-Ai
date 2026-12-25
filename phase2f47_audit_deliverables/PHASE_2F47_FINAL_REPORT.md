# Phase 2F-47 — Final Investigation & Implementation Plan Report

**Report Date:** 2026-11-01  
**Project:** EduPath AI  
**Scope:** RIASEC Evidence Model Resolution & Scorer Repair Safety Audit  
**Status:** Investigation and Design Completed (Zero production code changed, zero DB records modified).

---

## 1. Summary of Completed Deliverables

All required design documents and audit artifacts have been saved in:  
[`phase2f47_audit_deliverables/`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/phase2f47_audit_deliverables/)

1. [`RIASEC_EVIDENCE_POLICY_COMPARISON.md`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/phase2f47_audit_deliverables/RIASEC_EVIDENCE_POLICY_COMPARISON.md): Four-state evidence semantics, opportunity vs. endorsement counts, and JSON contracts.
2. [`COURSE_FIT_POLICY_ANALYSIS.md`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/phase2f47_audit_deliverables/COURSE_FIT_POLICY_ANALYSIS.md): Comprehensive analysis of three CourseFit policies, justification for Policy C preserving the frozen formula.
3. [`MAPPING_PARSER_TEST_PLAN.md`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/phase2f47_audit_deliverables/MAPPING_PARSER_TEST_PLAN.md): Delimiter comma defect analysis, regex hardening, and 11 verified test cases.
4. [`V15_SQL_SAFETY_REVIEW.md`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/phase2f47_audit_deliverables/V15_SQL_SAFETY_REVIEW.md): 48-option audit (0 mismatches), transactional MySQL 8.0 InnoDB review, and hardened assertion procedures.
5. [`LEGACY_NULL_GUARD_DESIGN.md`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/phase2f47_audit_deliverables/LEGACY_NULL_GUARD_DESIGN.md): Minimal defensive guard in `RuleBasedRecommendationEngine.java` preventing HTTP 500 crashes.

---

## 2. Distinction of Facts, Proposals, Assumptions, and Decisions

### A. Verified Existing Behavior (Inspected Facts)
- `PersonalityScorer.java` (lines 38–42) only registers dimensions present in the user's selected answers (`evidenceCounts`). Unendorsed dimensions are omitted from `riasecProfiles`.
- `CourseFitCalculator.java` (lines 63–76) throws `IllegalArgumentException` if `studentScores` is null or empty. It expects valid RIASEC keys and computes a linear combination without reading diagnostics.
- `CourseRecommendationExplanationService.java` (lines 140–145) checks `evidenceCounts.get(dim) > 0` before allowing a dimension to be classified as a strength.
- `MappingParser.java` (line 10) captures `, C` as the domain name when parsing `R 0.75, C 0.25` due to inclusion of comma in `[A-Za-z &,-]`.
- `RuleBasedRecommendationEngine.java` (line 48) calls `primary.name()` synchronously during quiz submission; if `primary` is null, an unhandled NPE results in HTTP 500.
- All 13 questions currently exist in MySQL `questions` table (`UNI-PER-01`..`12` and `UNI-MR-01`).

### B. Proposed Behavior (Recommended Changes)
- **Scorer Evidence Model:** Output all 6 RIASEC dimensions to `riasecProfiles` for full assessments ($0.00$ for unendorsed with $O_D > 0$). Populate `opportunityCounts`, `evidenceCounts`, and `measurementStatus` in `diagnosticMetricsJson`.
- **MappingParser Hardening:** Update regex group cleaning to strip leading non-alphanumerics (`replaceAll("^[^A-Za-z0-9]+", "")`), cleanly handling commas, arrows, and punctuation.
- **V15 Migration:** Execute the 13 updates inside a transactional stored procedure with explicit `ROW_COUNT() = 1` assertions and post-update `JSON_VALID` checks.
- **Legacy Engine Guard:** Add `if (primary == null || secondary == null) { log.warn(...); return List.of(); }` to safely bypass V1 recommendations when RIASEC is unmeasured.

### C. Unverified Assumptions
- *None remaining.* All 48 mapping weights, option texts, SQL rows, and Java parser paths have been empirically verified.

### D. Decisions Requiring Human Approval
1. **Approval of Policy C:** Confirm assigning `0.00` to unendorsed RIASEC dimensions in `riasecProfiles` while recording `evidenceCounts: 0` in `diagnosticMetricsJson`.
2. **Approval of V15 Migration Execution:** Authorize placing `V15__repair_v2_personality_and_mr_question_options.sql` into Flyway migrations directory.
3. **Approval of Legacy Null Guard:** Authorize the defensive guard in `RuleBasedRecommendationEngine.java`.

---

## 3. Implementation Order for Next Phase

Once approved, implementation should proceed strictly in this sequence:
1. Apply regex hardening in [`MappingParser.java`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/backend/src/main/java/com/edupath/ai/service/scoring/scorer/MappingParser.java).
2. Apply 6-dimension canonical output in [`PersonalityScorer.java`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/backend/src/main/java/com/edupath/ai/service/scoring/scorer/PersonalityScorer.java).
3. Apply null guard in [`RuleBasedRecommendationEngine.java`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/backend/src/main/java/com/edupath/ai/service/recommendation/RuleBasedRecommendationEngine.java).
4. Stage hardened `V15__repair_v2_personality_and_mr_question_options.sql` in `backend/src/main/resources/db/migration/`.
5. Run automated test suite to verify end-to-end quiz submission and recommendation generation.
