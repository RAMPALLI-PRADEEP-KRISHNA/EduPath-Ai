# Phase 2F-52: CourseProfile and CourseFit Readiness Audit Report

**Project**: EduPath AI  
**Phase**: 2F-52 (CourseProfile and CourseFit Readiness Audit)  
**Date**: December 21, 2026  
**Status**: Completed (Read-Only) — Awaiting Approval Before Phase 2F-53  

---

## 1. Status Table

| Task | Status | Evidence |
|---|---|---|
| **CourseProfile Entity, DTOs, Repo, Service & Controller Audit** | Complete | Inspected `CourseProfile.java`, `CourseProfileStatus.java`, `CourseProfileRepository.java`, `CourseProfileValidator.java`, `CourseProfileAdminService.java`, `CourseProfileAdminController.java`. |
| **CourseFit, Ranker & Explanation Service Audit** | Complete | Inspected `CourseFitCalculator.java`, `CourseRecommendationRanker.java`, `V2RecommendationOrchestrator.java`, `CourseRecommendationExplanationService.java`. |
| **Read-Only MySQL `course_profiles` Audit** | Complete | Executed `DbAuditCourseProfiles` (`SELECT` only) against all 5 pilot `REVIEW` profiles (`id=1..5`). |
| **Strict Guardrails Compliance** | Preserved | Zero code, SQL, or frontend files modified; zero DB records altered; `0` `CourseProfile`s activated; frozen `CourseFit` weights/formula untouched. |

---

## 2. CourseProfile Readiness Report

### 2.1 Entity, JSON Columns & Immutability (`CourseProfile.java`)
- **Fields**: `course` (`@ManyToOne`, `nullable=false`), `version` (`nullable=false`), `status` (`CourseProfileStatus` enum stored as `VARCHAR`), `source` (`CourseProfileSource` enum stored as `VARCHAR`).
- **Weight & Provenance JSON Columns**: `interest_weights_json`, `aptitude_weights_json`, `riasec_weights_json`, `study_weights_json`, `situational_weights_json`, `provenance_metadata_json` (all `TEXT`).
- **Getters**: Return `Collections.unmodifiableMap(...)` for all 5 weight maps.

### 2.2 Status Lifecycle & Governance (`CourseProfileAdminService.java`, `CourseProfileAdminController.java`)
- **Enum States (`CourseProfileStatus`)**: `DRAFT`, `REVIEW`, `VALIDATED`, `ACTIVE`, `ARCHIVED`.
- **Implemented Transitions**:
  - `createDraft`: `-> DRAFT` (checks `findByCourseIdAndVersion` uniqueness).
  - `updateDraft`: `DRAFT -> DRAFT` (rejects any non-`DRAFT` profile, protecting `REVIEW`, `ACTIVE`, and `ARCHIVED` from in-place edits).
  - `submitForReview`: `DRAFT -> REVIEW` (runs `CourseProfileValidator.validateProfile`).
  - `reviewProfile`: `REVIEW -> REVIEW` (records `secondaryReviewerId`, `reviewedAt`, `evidenceMatrixReferences`, `relevanceJustifications`, `ReviewDecision` `APPROVED`/`REJECTED`; runs `validateProfile`).
  - `unlockCorrection`: `REVIEW` (`REJECTED` only) `-> DRAFT` (archives prior review into `previousReviews`).
  - `activateProfile`: `REVIEW` (`APPROVED` only) `-> ACTIVE` (checks `findByCourseIdAndStatus(courseId, ACTIVE).isEmpty()` and runs `validateProfile`).
  - `archiveProfile`: `ACTIVE -> ARCHIVED` (records `archivedBy`, `archivedAt`).
- **Validation Rules (`CourseProfileValidator`)**:
  - Interest (`12`), Aptitude (`5`), RIASEC (`6`), Situational (`4`): exact key match, no nulls, no negatives, sum `== 1.0000`.
  - Study (`5` pairs): exact left/right pair names, no negatives, each pair `leftWeight + rightWeight == 1.0000`.

---

## 3. CourseFit Audit

### 3.1 Dimension Counts & Frozen Formula (`CourseFitCalculator.java`)
- **Verified Counts**: Interest = `12`, Aptitude = `5`, RIASEC = `6`, Study pairs = `5` (`100 - |studentPref - coursePref|`), Situational = `4`.
- **Verified Frozen Formula**:
  `CourseFit = 0.30 * InterestCompatibility + 0.25 * AptitudeCompatibility + 0.20 * RIASECCompatibility + 0.15 * StudyCompatibility + 0.10 * SituationalCompatibility`
- **Mental Readiness & External Influence**: Strictly excluded from `CourseFitCalculator`.

### 3.2 Ranking Tie-Breakers & `TOP_N` (`CourseRecommendationRanker.java`, `V2RecommendationOrchestrator.java`)
- Queries `courseProfileRepository.findByStatus(CourseProfileStatus.ACTIVE)`.
- Sorts deterministically: `courseFit DESC`, `interestCompatibility DESC`, `aptitudeCompatibility DESC`, `courseId ASC`.
- Limits to `topN = 5` (`V2RecommendationOrchestrator` line 38).
- Sets `closeScoreTie = true` for adjacent top results within `1.0` point.

### 3.3 Missing-vs-Zero & Student Evidence Handling
- **Missing Keys (`validateStudentCompleteness`)**: `CourseFitCalculator` requires every key in `INTEREST_DIMS` (12), `APTITUDE_DIMS` (5), `RIASEC_DIMS` (6), `SITUATIONAL_DIMS` (4), and `STUDY_PAIRS` (5 left keys) to be present and non-null in `0..100`.
  - **Impact of Phase 2F-51 Defect #1**: Because `interest_profile_json={}`, `study_profile_json={}`, and `situational_profile_json={}` in the live E2E `FeatureSnapshot`, `CourseFitCalculator` will throw `IllegalArgumentException` (`Student Interest is missing required dimension...`) as soon as any `CourseProfile` is activated!
  - **Impact of `UNMEASURED_NOT_PRESENT` RIASEC**: Since `PersonalityScorer` omits `UNMEASURED_NOT_PRESENT` (`O_D = 0`) dimensions from `riasec_profile_json`, a partial battery missing a RIASEC dimension would also cause `CourseFitCalculator` to throw `IllegalArgumentException`. (A full 12-question `UNI-PER` battery covers all 6 dimensions.)
- **Zero Values (`MEASURED_ZERO_PREFERENCE`) & Low Evidence (`INSUFFICIENT_EVIDENCE`)**: `CourseFitCalculator` does not consult `diagnosticMetricsJson`. `0.00` contributes `0` to the dot product without re-normalizing, and `INSUFFICIENT_EVIDENCE` scores are weighted identically to `MEASURED_SUFFICIENT`.

---

## 4. Database Data Validation Report (`course_profiles`)

All 5 pilot rows (`id=1..5`: `Computer Science`, `Nursing`, `Mechanical Engineering`, `Business Administration`, `Graphic Design`) were inspected via `SELECT`:
- **Status & Source**: All 5 are `version=1.0`, `status=REVIEW`, `source=EXPERT_BASELINE` (`0` `ACTIVE`).
- **Weight Completeness & Sums**:
  - `interest`: `12/12` keys, sum `= 1.0`, `negatives=0` (7–9 explicit `0.00` weights per course).
  - `aptitude`: `5/5` keys, sum `= 1.00`, `zeros=0`, `negatives=0`.
  - `riasec`: `6/6` keys, sum `= 1.0`, `negatives=0` (1–2 explicit `0.00` weights per course).
  - `study`: `5/5` pairs, `invalidSumPairs=0`.
  - `situational`: `4/4` keys, sum `= 1.0`, `zeros=0`, `negatives=0`.
- **Provenance**: `relevanceJustifications` populated on all 5; `secondaryReviewerId=null`, `reviewedAt=null`, `reviewDecision=null`, `evidenceMatrixReferences=[]`. None can be activated until formally reviewed (`APPROVED`) via `reviewProfile`.

---

## 5. Identified Architectural Limitations & Recommended Corrections

1. **Blocker for Activation — Phase 2F-51 Defect #1 (`V9` `options_json`)**:
   - Before activating any `CourseProfile`, the malformed `options_json` rows in `UNI-INT-*`, `UNI-STY-*`, and `UNI-SJT-*` must be repaired (via a new Flyway migration) so `FeatureSnapshot` populates all 12 Interest, 5 Study, and 4 Situational dimensions instead of `{}`.
2. **`CourseRecommendationExplanationService` Categorical Mismatch**:
   - `generateExplanation` checks `"Exploring"`, `"Low"`, `"High"` against `mental_readiness_json` and `external_influence_json`, whereas live `FeatureSnapshot` stores canonical codes (`HIGH_CLARITY_SPECIFIC`, `ACTIVE_EXPLORATION`, `SOLE_OWNERSHIP`, `EXPLICIT_AWARENESS`). Context alerts will not fire unless mapped to canonical codes.
   - `processDimensions` allows `evidenceCounts.get(dim) > 0` (`evidence = 1`) as a Strength candidate when score $\ge 75$; consider tightening to `evidence >= 2` (`MEASURED_SUFFICIENT`) in a future explanation-hardening phase.
3. **Unused `VALIDATED` Lifecycle State & Exception Inconsistency**:
   - `CourseProfileStatus.VALIDATED` is unused (`activateProfile` checks `REVIEW` + `APPROVED`).
   - `archiveProfile`, `getProfile`, `reviewProfile`, and `activateProfile` still throw generic `RuntimeException` instead of `IllegalArgumentException`/`IllegalStateException`.
4. **No DB-Level Unique Constraint for `ACTIVE` Profile per Course**:
   - Duplicate-`ACTIVE` protection relies on service-level `findByCourseIdAndStatus` check; concurrent activation requests could race without a DB constraint or pessimistic lock.
5. **Missing-Dimension Policy in `CourseFitCalculator` (Alternative Options — Not Implemented)**:
   - *Option A (Status Quo)*: Keep strict `validateStudentCompleteness` rejection when any dimension is missing, and ensure the 63-question battery always covers all dimensions.
   - *Option B (Graceful Fallback)*: Treat missing/unmeasured dimensions as `0` or exclude-and-renormalize — **not recommended** without explicit product approval because it alters frozen `CourseFit` semantics.

---

## 6. Exit Criteria Status

- `CourseProfile` governance, `CourseFitCalculator`, `CourseRecommendationRanker`, `CourseRecommendationExplanationService`, and all 5 pilot DB rows audited.
- Zero files, weights, formulas, or database records modified (`0` `ACTIVE` `CourseProfile`s).
- **Ready for Phase 2F-53** upon user approval.
