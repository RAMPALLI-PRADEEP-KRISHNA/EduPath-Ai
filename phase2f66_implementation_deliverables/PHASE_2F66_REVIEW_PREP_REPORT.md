# Phase 2F-66 (Steps 66.1–66.5): Human SME `CourseProfile` Review Preparation Report

**Date**: December 25, 2026  
**Status**: Complete (Read-Only) — **All 5 Pilot Profiles Remain in `REVIEW` (`0` `ACTIVE`) Awaiting Genuine Human SME Review**

---

## 1. Status Table

| Task | Status | Evidence |
| :--- | :--- | :--- |
| **Step 66.1: Live DB Inspection (`SELECT` only)** | COMPLETE | Queried `course_profiles`, `courses`, and `course_career_pathways` in `edupath_ai`; all 5 pilot profiles (`id=1..5`, `v1.0`, `EXPERT_BASELINE`) confirmed `status = REVIEW`, `0` `ACTIVE`, all weight groups summing to `1.0000`. |
| **Step 66.2–66.3: Evidence Matrix & Missing Info Audit** | COMPLETE | Reviewed `PHASE_2F53_DATA_QUALITY_REPORT.md` and `COURSE_PROFILE_CS_INDEPENDENT_REVIEW.md`; confirmed `0–4` SME relevance ratings and `evidenceMatrixReferences` are missing for all 5 profiles. |
| **Step 66.4: Human SME Review Workbook** | COMPLETE | Created `phase2f66_implementation_deliverables/SME_COURSE_PROFILE_REVIEW_WORKBOOK.md` (`5` profiles × `32` dimensions = `160` rows + Admin Workflow Recording Guide). |
| **Step 66.5: Strict Guardrails & Pause** | VERIFIED | Zero DB/Java/React/Flyway changes; zero fabricated SME approvals/IDs; `CourseFit` weights (`0.30/0.25/0.20/0.15/0.10`) untouched. |

---

## 2. Live DB Verification of the 5 Pilot `CourseProfile`s (`edupath_ai`)

| ID | Course (`course_id`) | Category | Version / Source | Status | Weight Sums | Provenance & Missing Evidence |
| :---: | :--- | :--- | :--- | :---: | :--- | :--- |
| **1** | Computer Science (`1`) | Technology | `1.0` / `EXPERT_BASELINE` | `REVIEW` | All `1.0000` | `reviewDecision=null`, `evidenceMatrixReferences=[]`, placeholder course desc, empty pathway descs (`3` pathways). |
| **2** | Nursing (`2`) | Healthcare | `1.0` / `EXPERT_BASELINE` | `REVIEW` | All `1.0000` | `reviewDecision=null`, `evidenceMatrixReferences=[]`, placeholder course desc, empty pathway descs (`3` pathways). |
| **3** | Mechanical Engineering (`3`) | Engineering | `1.0` / `EXPERT_BASELINE` | `REVIEW` | All `1.0000` | `reviewDecision=null`, `evidenceMatrixReferences=[]`, placeholder course desc, empty pathway descs (`3` pathways). |
| **4** | Business Administration (`4`) | Business | `1.0` / `EXPERT_BASELINE` | `REVIEW` | All `1.0000` | `reviewDecision=null`, `evidenceMatrixReferences=[]`, placeholder course desc, empty pathway descs (`3` pathways). |
| **5** | Graphic Design (`5`) | Design | `1.0` / `EXPERT_BASELINE` | `REVIEW` | All `1.0000` | `reviewDecision=null`, `evidenceMatrixReferences=[]`, placeholder course desc, empty pathway descs (`3` pathways). |

---

## 3. Summary of Missing Expert Evidence & Governance Rules

Across all 5 pilot profiles (`EXPERT_BASELINE`), the following human SME artifacts are missing and **must not be fabricated**:
1. Independent Primary & Secondary SME **`0–4` relevance ratings** across all 32 domain rows per profile (`160` total).
2. Explicit **evidence source citations** (`evidenceMatrixReferences`, e.g., curriculum/syllabus or occupational standard IDs) and per-dimension justifications.
3. **Variance Check**: Any difference of **`>= 2`** between Primary and Secondary SME ratings on the `0–4` scale requires further review before approval.
4. Real academic course descriptions and career pathway descriptions (currently placeholder/empty from `V11`).

---

## 4. Human SME Review Workbook

- **Workbook Path**: [`phase2f66_implementation_deliverables/SME_COURSE_PROFILE_REVIEW_WORKBOOK.md`](SME_COURSE_PROFILE_REVIEW_WORKBOOK.md)
- Contains all 5 pilot profiles with exact live baseline weights, fillable `0–4` Primary/Secondary SME columns, variance (`>= 2`) flag column, Accept/Reject/Corrected action column, justification column, and the step-by-step **Admin Workflow Recording Guide** (`/admin/course-profiles` -> `review` -> optional `unlock-correction` -> `activate`).

---

## 5. Exact Human Input Required to Proceed

**STOPPING HERE** per Phase 2F-66 Step 66.5:
- To record approvals/corrections and activate any pilot `CourseProfile`, please provide **genuine completed human SME review decisions** (real reviewer identity, `0–4` ratings/approved weights, `evidenceMatrixReferences`, `relevanceJustifications`, and `APPROVED`/`REJECTED` decision per profile), OR instruct whether to proceed to **Phase 2F-67** while the 5 pilot profiles remain in `REVIEW`.
