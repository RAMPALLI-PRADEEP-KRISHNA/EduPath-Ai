# CourseProfile Provenance Data Correction & Review Readiness Audit Plan

**Phase**: 2F-28  
**Date**: October 31, 2026  
**Target Entities**: Pilot `CourseProfile` Records (ID 1 through 5)  
**Status**: `CORRECTION PLAN READY — APPROVAL REQUIRED`

---

## 1. Confirmed Root Cause Analysis

### 1.1 Structural Investigation
An end-to-end code inspection was conducted across:
- Entity: [`CourseProfile.java`](file:///C:/Users/rampa/Downloads/EduPath-Ai-main/EduPath-Ai-main/backend/src/main/java/com/edupath/ai/entity/course/CourseProfile.java)
- Model: [`ProvenanceMetadata.java`](file:///C:/Users/rampa/Downloads/EduPath-Ai-main/EduPath-Ai-main/backend/src/main/java/com/edupath/ai/entity/course/ProvenanceMetadata.java)
- Service: [`CourseProfileAdminService.java`](file:///C:/Users/rampa/Downloads/EduPath-Ai-main/EduPath-Ai-main/backend/src/main/java/com/edupath/ai/service/admin/CourseProfileAdminService.java)
- Validator: [`CourseProfileValidator.java`](file:///C:/Users/rampa/Downloads/EduPath-Ai-main/EduPath-Ai-main/backend/src/main/java/com/edupath/ai/service/course/CourseProfileValidator.java)
- Migration: [`V11__seed_pilot_course_profiles.sql`](file:///C:/Users/rampa/Downloads/EduPath-Ai-main/EduPath-Ai-main/backend/src/main/resources/db/migration/V11__seed_pilot_course_profiles.sql)

### 1.2 The Defect Mechanism
In Flyway migration `V11__seed_pilot_course_profiles.sql`, the 5 pilot course profiles were inserted with hand-crafted, informal JSON strings in the `provenance_metadata_json` column:
```json
{
  "author": "Pilot Data Migration",
  "reviewer": "Expert Baseline Setup",
  "rationale": "..."
}
```

When [`ProfileJsonUtils.parseProvenance()`](file:///C:/Users/rampa/Downloads/EduPath-Ai-main/EduPath-Ai-main/backend/src/main/java/com/edupath/ai/util/ProfileJsonUtils.java#L61) deserializes this JSON into [`ProvenanceMetadata.java`](file:///C:/Users/rampa/Downloads/EduPath-Ai-main/EduPath-Ai-main/backend/src/main/java/com/edupath/ai/entity/course/ProvenanceMetadata.java), Jackson uses `@JsonAlias` annotations:
- `@JsonAlias({"author"})` maps `"author"` to `primaryReviewerId`.
- `@JsonAlias({"reviewer"})` maps `"reviewer"` to `secondaryReviewerId`.
- `@JsonAlias({"rationale"})` maps `"rationale"` to `relevanceJustifications`.

This produces three distinct data-quality and workflow defects:
1. **Synthetic / Misleading Identities**:
   - `primaryReviewerId` is populated with `"Pilot Data Migration"`. However, in the application architecture ([`CourseProfileAdminService.activateProfile()`](file:///C:/Users/rampa/Downloads/EduPath-Ai-main/EduPath-Ai-main/backend/src/main/java/com/edupath/ai/service/admin/CourseProfileAdminService.java#L262)), `primaryReviewerId` is the formal identifier of the administrator who activates the profile.
   - `secondaryReviewerId` is populated with `"Expert Baseline Setup"`. In the domain model ([`CourseProfileAdminService.reviewProfile()`](file:///C:/Users/rampa/Downloads/EduPath-Ai-main/EduPath-Ai-main/backend/src/main/java/com/edupath/ai/service/admin/CourseProfileAdminService.java#L214)), `secondaryReviewerId` represents the certified reviewer who performed the curriculum review. No human review has taken place.
2. **Missing Review Lifecycle State**:
   - `reviewDecision` is `null`. In the domain model, a profile in `REVIEW` status must have a formal review decision (`ReviewDecision.APPROVED` or `REJECTED`) before it can transition to any other lifecycle state.
   - `reviewedAt` is `null`.
   - `evidenceMatrixReferences` is `null` (not even an empty list `[]`).
3. **Serialization Asymmetry**:
   - The raw database records contain legacy keys (`author`, `reviewer`, `rationale`). Once Jackson serializes a `ProvenanceMetadata` object, it emits the canonical property names (`primaryReviewerId`, `secondaryReviewerId`, `relevanceJustifications`). This creates an inconsistency between freshly seeded profiles and updated profiles.

### 1.3 Review & Activation Impact
- **Formal Review Submission (`POST /api/admin/course-profiles/{id}/review`)**: **NOT BLOCKED.**  
  [`CourseProfileAdminService.reviewProfile()`](file:///C:/Users/rampa/Downloads/EduPath-Ai-main/EduPath-Ai-main/backend/src/main/java/com/edupath/ai/service/admin/CourseProfileAdminService.java#L183) accepts a `CourseProfileReviewRequest` containing genuine reviewer evidence and overwrites the metadata cleanly.
- **Direct Profile Activation (`POST /api/admin/course-profiles/{id}/activate`)**: **STRICTLY BLOCKED.**  
  [`CourseProfileAdminService.activateProfile()`](file:///C:/Users/rampa/Downloads/EduPath-Ai-main/EduPath-Ai-main/backend/src/main/java/com/edupath/ai/service/admin/CourseProfileAdminService.java#L242) checks:
  ```java
  if (metadata == null || metadata.getReviewDecision() != ReviewDecision.APPROVED) {
      throw new RuntimeException("Course profile has not been approved for activation.");
  }
  ```
  Because `reviewDecision` is `null`, any direct activation attempt immediately fails with an exception.
- **Correction Unlocking (`POST /api/admin/course-profiles/{id}/unlock-correction`)**: **BLOCKED.**  
  Requires `metadata.getReviewDecision() == ReviewDecision.REJECTED`.

---

## 2. Affected Profiles Audit

All 5 pilot course profiles in [`V11__seed_pilot_course_profiles.sql`](file:///C:/Users/rampa/Downloads/EduPath-Ai-main/EduPath-Ai-main/backend/src/main/resources/db/migration/V11__seed_pilot_course_profiles.sql) are identically affected:

| Profile ID | Course Name | Category | Version | Status | Source | Weight Sum Validity | Provenance Completeness | Activation Readiness |
| :---: | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| **1** | Computer Science | Technology | 1.0 | `REVIEW` | `EXPERT_BASELINE` | **VALID** ($\sum = 1.0000$) | **INCOMPLETE (Informal/Nulls)** | **NOT READY** (Needs Review) |
| **2** | Nursing | Healthcare | 1.0 | `REVIEW` | `EXPERT_BASELINE` | **VALID** ($\sum = 1.0000$) | **INCOMPLETE (Informal/Nulls)** | **NOT READY** (Needs Review) |
| **3** | Mechanical Engineering | Engineering | 1.0 | `REVIEW` | `EXPERT_BASELINE` | **VALID** ($\sum = 1.0000$) | **INCOMPLETE (Informal/Nulls)** | **NOT READY** (Needs Review) |
| **4** | Business Administration | Business | 1.0 | `REVIEW` | `EXPERT_BASELINE` | **VALID** ($\sum = 1.0000$) | **INCOMPLETE (Informal/Nulls)** | **NOT READY** (Needs Review) |
| **5** | Graphic Design | Design | 1.0 | `REVIEW` | `EXPERT_BASELINE` | **VALID** ($\sum = 1.0000$) | **INCOMPLETE (Informal/Nulls)** | **NOT READY** (Needs Review) |

---

## 3. Metadata Structure Comparison

### 3.1 Existing V11 Structure (Informal / Pseudo-Identities)
```json
{
  "author": "Pilot Data Migration",
  "reviewer": "Expert Baseline Setup",
  "rationale": "<Baseline Rationale Text>"
}
```

### 3.2 Canonical Target Structure (Schema-Aligned / Unreviewed State)
```json
{
  "primaryReviewerId": null,
  "secondaryReviewerId": null,
  "evidenceMatrixReferences": [],
  "relevanceJustifications": "<Preserved Baseline Rationale Text>",
  "reviewedAt": null,
  "validatedAt": null,
  "reviewDecision": null,
  "archivedBy": null,
  "archivedAt": null,
  "previousReviews": []
}
```

### 3.3 Key Field Mappings & Rationale
1. `primaryReviewerId: null` — Eliminates the fake `"Pilot Data Migration"` identity. This field is explicitly reserved for the administrator who activates the profile.
2. `secondaryReviewerId: null` — Eliminates the fake `"Expert Baseline Setup"` identity. This field will be populated by the authentic SME reviewer upon calling `/api/admin/course-profiles/{id}/review`.
3. `evidenceMatrixReferences: []` — Replaces `null` with an empty JSON array. Explicitly indicates that no evidence documents have been formally reviewed yet, without fabricating fake citations.
4. `relevanceJustifications: "<Preserved Baseline Text>"` — Preserves the original pedagogical rationale established during pilot baseline setup.
5. `reviewDecision: null` — Accurately reflects an unreviewed profile awaiting human SME evaluation.
6. `reviewedAt: null` & `validatedAt: null` — No review or activation timestamps are fabricated.
7. `previousReviews: []` — Empty history list conforming to Jackson model.

---

## 4. Proposed Correction & Migration Plan

### 4.1 Schema vs. Data Migration
- **Database Schema**: The table `course_profiles` already defines `provenance_metadata_json TEXT`. No DDL (table altering) is necessary.
- **Data Migration**: A new Flyway migration **`V14__clean_pilot_course_profile_provenance.sql`** will be introduced.

### 4.2 Proposed Migration Script: `V14__clean_pilot_course_profile_provenance.sql`
```sql
-- V14__clean_pilot_course_profile_provenance.sql
-- Normalize pilot CourseProfile provenance metadata to canonical schema fields.
-- Preserves all weights, versions, statuses, and baseline rationales.
-- Clears synthetic placeholder reviewer identities and sets unreviewed state.

UPDATE course_profiles 
SET provenance_metadata_json = '{"primaryReviewerId":null,"secondaryReviewerId":null,"evidenceMatrixReferences":[],"relevanceJustifications":"Emphasizes logical and analytical problem-solving in computational contexts, while retaining moderate practical application relevance.","reviewedAt":null,"validatedAt":null,"reviewDecision":null,"archivedBy":null,"archivedAt":null,"previousReviews":[]}',
    updated_at = CURRENT_TIMESTAMP
WHERE id = 1 AND course_id = 1;

UPDATE course_profiles 
SET provenance_metadata_json = '{"primaryReviewerId":null,"secondaryReviewerId":null,"evidenceMatrixReferences":[],"relevanceJustifications":"Heavily emphasizes stakeholder awareness and practical action orientation required for active patient care scenarios.","reviewedAt":null,"validatedAt":null,"reviewDecision":null,"archivedBy":null,"archivedAt":null,"previousReviews":[]}',
    updated_at = CURRENT_TIMESTAMP
WHERE id = 2 AND course_id = 2;

UPDATE course_profiles 
SET provenance_metadata_json = '{"primaryReviewerId":null,"secondaryReviewerId":null,"evidenceMatrixReferences":[],"relevanceJustifications":"Balances realistic physical application with investigative analytical methodologies in structural and system design.","reviewedAt":null,"validatedAt":null,"reviewDecision":null,"archivedBy":null,"archivedAt":null,"previousReviews":[]}',
    updated_at = CURRENT_TIMESTAMP
WHERE id = 3 AND course_id = 3;

UPDATE course_profiles 
SET provenance_metadata_json = '{"primaryReviewerId":null,"secondaryReviewerId":null,"evidenceMatrixReferences":[],"relevanceJustifications":"Focuses strongly on enterprising initiative, stakeholder negotiation, and structural prioritization within organizational settings.","reviewedAt":null,"validatedAt":null,"reviewDecision":null,"archivedBy":null,"archivedAt":null,"previousReviews":[]}',
    updated_at = CURRENT_TIMESTAMP
WHERE id = 4 AND course_id = 4;

UPDATE course_profiles 
SET provenance_metadata_json = '{"primaryReviewerId":null,"secondaryReviewerId":null,"evidenceMatrixReferences":[],"relevanceJustifications":"Requires high artistic aptitude, spatial pattern recognition, and flexible adaptive response to design problems.","reviewedAt":null,"validatedAt":null,"reviewDecision":null,"archivedBy":null,"archivedAt":null,"previousReviews":[]}',
    updated_at = CURRENT_TIMESTAMP
WHERE id = 5 AND course_id = 5;
```

---

## 5. Scope & Safety Invariants

The proposed correction strictly maintains every required project invariant:
- **Zero Weight Changes**: 0% change to Interest, Aptitude, RIASEC, Study Pairs, or Situational weights.
- **Zero Version Changes**: All profiles remain `version = "1.0"`.
- **Zero Status Changes**: All profiles remain in `status = "REVIEW"`.
- **No Invented Identities**: No fake reviewer IDs or activator IDs.
- **No Fabricated Evidence**: `evidenceMatrixReferences` is an empty list `[]`.
- **No Fabricated Timestamps**: `reviewedAt` and `validatedAt` remain `null`.
- **No Activation Bypass**: Activation continues to be blocked by `reviewDecision == null`.

---

## 6. Risks & Mitigation

| Risk | Likelihood | Impact | Mitigation Strategy |
| :--- | :---: | :---: | :--- |
| **Breaking existing deserialization** | Low | High | `ProvenanceMetadata` already defines all canonical fields natively. `@JsonAlias` was only a fallback. |
| **Breaking `CourseProfilePilotDataTest`** | None | Low | `CourseProfilePilotDataTest` tests hardcoded in-memory objects and only validates weight dimensions via `validator.validateProfile()`, which does not inspect provenance. |
| **Premature activation** | None | Critical | Because `reviewDecision` is explicitly `null`, `activateProfile()` continues to reject activation attempts with `RuntimeException`. |
| **Data loss of rationale text** | None | Medium | The baseline rationale for each of the 5 courses is copied verbatim into `relevanceJustifications`. |

---

## 7. Rollback Plan

If any issue arises following the application of `V14`:
1. **Rollback SQL Script**:
   ```sql
   UPDATE course_profiles SET provenance_metadata_json = '{"author":"Pilot Data Migration","reviewer":"Expert Baseline Setup","rationale":"Emphasizes logical and analytical problem-solving in computational contexts, while retaining moderate practical application relevance."}', updated_at = CURRENT_TIMESTAMP WHERE id = 1;
   UPDATE course_profiles SET provenance_metadata_json = '{"author":"Pilot Data Migration","reviewer":"Expert Baseline Setup","rationale":"Heavily emphasizes stakeholder awareness and practical action orientation required for active patient care scenarios."}', updated_at = CURRENT_TIMESTAMP WHERE id = 2;
   UPDATE course_profiles SET provenance_metadata_json = '{"author":"Pilot Data Migration","reviewer":"Expert Baseline Setup","rationale":"Balances realistic physical application with investigative analytical methodologies in structural and system design."}', updated_at = CURRENT_TIMESTAMP WHERE id = 3;
   UPDATE course_profiles SET provenance_metadata_json = '{"author":"Pilot Data Migration","reviewer":"Expert Baseline Setup","rationale":"Focuses strongly on enterprising initiative, stakeholder negotiation, and structural prioritization within organizational settings."}', updated_at = CURRENT_TIMESTAMP WHERE id = 4;
   UPDATE course_profiles SET provenance_metadata_json = '{"author":"Pilot Data Migration","reviewer":"Expert Baseline Setup","rationale":"Requires high artistic aptitude, spatial pattern recognition, and flexible adaptive response to design problems."}', updated_at = CURRENT_TIMESTAMP WHERE id = 5;
   DELETE FROM flyway_schema_history WHERE version = '14';
   ```
2. Because the migration performs only `UPDATE` operations on a single column, rollback is instantaneous, deterministic, and leaves no residual side effects.

---

## 8. Test Plan

To verify the correction once implemented:
1. **Deserialization Unit Test**:
   - Verify that Jackson deserializes the canonical `V14` JSON into `ProvenanceMetadata` with `primaryReviewerId == null`, `secondaryReviewerId == null`, `evidenceMatrixReferences.isEmpty() == true`, `reviewDecision == null`, and non-blank `relevanceJustifications`.
2. **Review Workflow Test**:
   - Verify that submitting a review via `CourseProfileAdminService.reviewProfile()` cleanly sets `secondaryReviewerId`, `reviewedAt`, `evidenceMatrixReferences`, and `reviewDecision`.
3. **Activation Guard Test**:
   - Verify that `CourseProfileAdminService.activateProfile()` continues to throw `RuntimeException("Course profile has not been approved for activation.")` for all 5 unapproved profiles.
4. **Correction Unlock Guard Test**:
   - Verify that `unlockCorrection()` rejects unlocking since `reviewDecision != ReviewDecision.REJECTED`.
5. **Pilot Profile Validation Test**:
   - Run `CourseProfilePilotDataTest` and `CourseProfileAdminTest` to confirm all existing tests pass.
6. *Environment Note*: Maven CLI (`mvn`) is not installed in the Windows environment PATH. Automated test execution requires either configuring Maven or using a standalone JUnit test runner.

---

## 9. Final Decision & Status

```
CORRECTION PLAN READY — APPROVAL REQUIRED
```

No production code, entity models, database migrations, or course profile weights have been modified during this phase. Implementation of Flyway migration `V14__clean_pilot_course_profile_provenance.sql` awaits user approval.
