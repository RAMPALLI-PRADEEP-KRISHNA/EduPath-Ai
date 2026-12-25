# Critical Implementation Defect Report — Computer Science CourseProfile & Governance

---

## Executive Summary
This report documents confirmed implementation defects, architectural risks, and design mismatches identified during the evidence audit of the existing **Computer Science CourseProfile ID 1** and related governance subsystems in EduPath AI.

All findings are substantiated by source code references, database migration constraints, and official university curriculum evidence from Kalasalingam Academy of Research and Education (KARE).

---

## 1. Confirmed Implementation Defects

### DEFECT-01: Hardcoded Zero Weights for Dimensions Mandated by the University Curriculum
- **Severity**: **HIGH**
- **Affected File / Record**:
  - `backend/src/main/resources/db/migration/V11__seed_pilot_course_profiles.sql` (Line 9: `interest_weights_json` and Line 11: `riasec_weights_json`)
  - `course_profiles` table, Record ID `1`.
- **Evidence Supporting Finding**:
  1. `Creative & Design` is assigned `0.0000`, yet `KARE-CSE-2021` (Page 14) explicitly includes `213CSE3318 User Interface Design` (4 credits) in the Software Development stream and `215CSE2201 / 215CSE3202 Design Project I & II` (6 credits) in Experiential Core.
  2. `Communication & Media` is assigned `0.0000`, yet `KARE-CSE-2021` (Page 4, PO10) explicitly mandates effective technical communication, and `KARE-REG-2021` (Page 36, Table 9) mandates non-credit Soft Skills & English proficiency with Cambridge BEC / TOEFL / IELTS passing benchmarks.
  3. `Business & Entrepreneurship` is assigned `0.0000`, yet `KARE-CSE-2021` (Page 3, PEO3 & Page 9) explicitly includes Entrepreneurship and Innovation in the Foundation Core.
  4. `Social (S)` in RIASEC is assigned `0.0000`, yet `KARE-CSE-2021` (Page 15) mandates `216CSE3201 Community Service Project` (3 credits) and ABET CAC Outcome 5 teamwork.
- **Why It is Incorrect or Risky**:
  Assigning absolute zero (`0.0000`) mathematically zeroes out a student's score in that dimension during CourseFit calculation (`weight * score = 0`), completely ignoring genuine student strengths in UI/UX design, technical communication, and team leadership, which are required for university success.
- **Recommended Correction**:
  During the formal CourseProfile review phase, adjust the heuristic weights to reallocate small non-zero baselines (e.g., `0.05` for Creative/Design, `0.05` for Communication, `0.05` for Social) with commensurate reductions to the over-weighted 50% Tech / 30% Data dimensions, ensuring $\sum = 1.0000$.

---

### DEFECT-02: Absence of Student Admission Cohort / Regulation Tracking in the Data Model
- **Severity**: **MEDIUM**
- **Affected File / Class**:
  - `backend/src/main/java/com/edupath/ai/entity/Student.java`
  - `backend/src/main/java/com/edupath/ai/entity/QuizSession.java`
- **Evidence Supporting Finding**:
  `KARE-REG-2021` (Section 1c) applies to the 2021–2024 cohorts, while `KARE-REG-2025` (Section 1c) applies to the 2025+ cohorts. The university curriculum changes between regulations (e.g., 2018 required 5 credits of Physics and 5 credits of Chemistry; 2021 changed this to integrated Foundation Core). However, the `Student` entity only contains `id`, `name`, `email`, `role`, and timestamps. It does not track admission year or curriculum regulation version.
- **Why It is Incorrect or Risky**:
  The system assumes a single static CourseProfile version applies to all students of a course, regardless of whether the student entered under the 2018, 2021, or 2025 regulations.
- **Recommended Correction**:
  In a future schema update, add `admission_year` or `curriculum_regulation` to the `Student` or `QuizSession` metadata so that CourseProfile versioning (`version = '1.0'`, `'2.0'`) can match student admission cohorts.

---

### DEFECT-03: Under-Representation of Numerical Aptitude Relative to University Mathematics Load
- **Severity**: **MEDIUM**
- **Affected File / Record**:
  - `backend/src/main/resources/db/migration/V11__seed_pilot_course_profiles.sql` (Line 10: `aptitude_weights_json`)
  - `course_profiles` table, Record ID `1`.
- **Evidence Supporting Finding**:
  In `KARE-CSE-2021` (Page 9 & 11) and `KARE-REG-2021` (Page 24), students must complete at least 15 credits of rigorous mathematics (Discrete Mathematics, Calculus, Linear Algebra, Probability & Statistics). However, the pilot profile assigns `Numerical` aptitude only **0.1000** (10%), while `Pattern` is assigned **0.2000** (20%) and `Logical` **0.4000** (40%).
- **Why It is Incorrect or Risky**:
  A student with weak numerical mathematics skills may receive a deceptively high CourseFit score based on pattern recognition alone, despite facing 4 semesters of university mathematics.
- **Recommended Correction**:
  Rebalance the aptitude distribution to allocate at least 15%–20% to Numerical aptitude to accurately reflect the 15-credit university mathematics requirement.

---

### DEFECT-04: Informal String-Based Provenance in Seed Migration
- **Severity**: **LOW**
- **Affected File / Record**:
  - `backend/src/main/resources/db/migration/V11__seed_pilot_course_profiles.sql` (Line 14: `provenance_metadata_json`)
- **Evidence Supporting Finding**:
  The seeded provenance JSON contains:
  ```json
  {"author":"Pilot Data Migration","reviewer":"Expert Baseline Setup","rationale":"..."}
  ```
  However, the application model [`ProvenanceMetadata.java`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/EduPath-Ai-main/backend/src/main/java/com/edupath/ai/entity/course/ProvenanceMetadata.java) models `secondaryReviewerId` (admin user ID string), `evidenceMatrixReferences` (List of citation strings), and `reviewDecision` (Enum: `APPROVED`, `REJECTED`). The informal keys `"author"` and `"reviewer"` from V11 are ignored by the typed Java entity mapper and not mapped to any formal reviewer identity.
- **Why It is Incorrect or Risky**:
  It creates a false impression that a review took place, whereas in reality `secondaryReviewerId`, `reviewedAt`, and `reviewDecision` remain `null`.
- **Recommended Correction**:
  No migration rewrite needed, but the governance workflow must formally record real reviewer credentials and verifiable citations via `POST /api/admin/course-profiles/{id}/review` prior to activation.

---

## 2. Summary Status

**IMPLEMENTATION DEFECTS FOUND** (Defects 01 through 04 documented above).  
No production code or database modifications have been applied during this audit phase.
