# Phase 2F-65: Read-Only Investigation of V9 Non-Personality `options_json`

**Date**: December 25, 2026  
**Scope**: Strictly Read-Only Repository & MySQL (`edupath_ai`) Audit — No files in `db/migration/` modified or created; no Flyway migrations executed; no MySQL records modified.

---

## Status Table

| Task | Status | Evidence |
| :--- | :--- | :--- |
| **Flyway History Inspection (`SELECT` only)** | VERIFIED | `flyway_schema_history` shows `V1`–`V15` applied (`success = 1`; `V15` checksum `-112897305`). |
| **All 63 Active Questions JSON Parse & Schema Audit** | VERIFIED | `14` rows (`UNI-INT-01..14`) fail `json.loads()` (`Invalid control character`); `17` rows (`UNI-STU-01..09`, `UNI-SIT-01..08`) are valid JSON but lack `mappingRaw`; `32` rows (`UNI-APT`, `UNI-PER`, `UNI-MR`, `UNI-EI`) are valid. |
| **Prefix Naming Resolution** | RESOLVED | Live MySQL & `edupath_ai_university_question_bank_v2.json` use **`UNI-STU-01..09`** (not `UNI-STY-*`) and **`UNI-SIT-01..08`** (not `UNI-SJT-*`). |
| **Authoritative Source Mapping** | VERIFIED | `edupath_ai_university_question_bank_v2.json` contains clean, valid JSON with canonical `mappingRaw` for all `31` affected questions. |
| **Draft `V16` SQL, Safeguards, Test & Rollback Plan** | COMPLETE | Ready for user review and explicit approval before Phase 2F-66. |

---

## A. Exact Affected Question IDs (31 Active Rows)

All **31** affected rows are active (`active = 1`) in `edupath_ai.questions`:

| Prefix | DB `id` Range | `question_id_code` | `category` | Count | Defect Type |
| :--- | :---: | :--- | :--- | :---: | :--- |
| `UNI-STU-*` *(docs sometimes say `UNI-STY`)* | `180`–`188` | `UNI-STU-01` .. `UNI-STU-09` | `STUDY_PERFORMANCE` | 9 | Valid JSON, **missing `mappingRaw`** (only `optionIndex`, `optionText`; `UNI-STU-06` also has literal `u2014`) |
| `UNI-INT-*` | `189`–`202` | `UNI-INT-01` .. `UNI-INT-14` | `INTEREST` | 14 | **Malformed JSON** (`Invalid control character` from unescaped newlines inside `mappingRaw`, plus literal `u2014`) |
| `UNI-SIT-*` *(docs sometimes say `UNI-SJT`)* | `203`–`205` | `UNI-SIT-04` .. `UNI-SIT-06` | `SITUATIONAL` | 3 | Valid JSON, **missing `mappingRaw`** (only `optionIndex`, `optionText`, plus literal `u2014`) |
| `UNI-SIT-*` | `206`–`210` | `UNI-SIT-01`, `02`, `03`, `07`, `08` | `SITUATIONAL` | 5 | Valid JSON with legacy V3 keys (`situationalSignal`, `evidenceLevel`, etc.), **missing `mappingRaw`** |
| **Total** | **`180`–`210`** | **31 distinct codes** | **3 categories** | **31** | **14 parse failures + 17 missing `mappingRaw`** |

*(Confirmed: `UNI-PER-01..12` and `UNI-MR-01..04` are all valid after `V15`, and `UNI-APT-01..12` + `UNI-EI-01..04` are valid.)*

---

## B. Existing Malformed / Incomplete JSON Values

1. **`UNI-INT-01` (`id=189`) .. `UNI-INT-14` (`id=202`)**:
   - **Exact Parse Error**: `Invalid control character at: line 1 column <N>` (Python `json.loads()` / Jackson `JsonParseException`) caused by literal unescaped newline characters (`\n`) inside `"mappingRaw": "- Technology & Computing: 0.75 | Data & Analytics: 0.25<NEWLINE>- **Signal measured:** ..."` and unescaped `u2014` in `optionText`/`mappingRaw`.
   - **Raw Sample (`id=189`, `UNI-INT-01`)**:
     ```text
     [{"optionIndex": 0, "optionText": "Work out how the different pieces of the registration system are connected u2014 search, seat allocation, payment u2014 ...", "mappingRaw": "- Technology & Computing: 0.75 | Data & Analytics: 0.25
     - **Signal measured:** ..."}]
     ```
2. **`UNI-STU-01` (`id=180`) .. `UNI-STU-09` (`id=188`)**:
   - **Schema Defect**: Missing `"mappingRaw"` key on all 4 options (`keys = ['optionIndex', 'optionText']`).
   - **Raw Sample (`id=180`, `UNI-STU-01`)**:
     ```json
     [{"optionIndex": 0, "optionText": "You'd set yourself a detailed week-by-week schedule with your own milestones, and follow it closely regardless of how the work is actually going."}, ...]
     ```
3. **`UNI-SIT-04`..`06` (`id=203..205`) & `UNI-SIT-01..03, 07..08` (`id=206..210`)**:
   - **Schema Defect**: Missing `"mappingRaw"` key on all 4 options (`id=203..205` have `['optionIndex', 'optionText']`; `id=206..210` have legacy V3 keys `['evidenceLevel', 'evidenceRole', 'optionIndex', 'optionText', 'riasecCrossCheck', 'scoringReason', 'situationalSignal']`).

---

## C. Expected Canonical JSON Values

For every one of the 31 affected questions (`UNI-STU-01..09`, `UNI-INT-01..14`, `UNI-SIT-01..08`), the canonical `options_json` is a valid JSON array of 4 option objects:
```json
[
  {
    "optionIndex": 0,
    "optionText": "<exact canonical optionText from edupath_ai_university_question_bank_v2.json>",
    "mappingRaw": "<exact single-line canonical mappingRaw from edupath_ai_university_question_bank_v2.json>"
  },
  ...
]
```
- **`UNI-INT-01..14`**: Clean single-line `mappingRaw` (e.g., `"Technology & Computing: 0.75 | Data & Analytics: 0.25"`), yielding all 12 canonical Interest dimensions.
- **`UNI-STU-01..09`**: Clean single-line `mappingRaw` (e.g., `"→ Structured 0.75, Planned 0.25"`), yielding all 10 canonical Study dimensions (`5` pairs).
- **`UNI-SIT-01..08`**: Clean single-line `mappingRaw` (e.g., `"→ Analytical Decision-Making 0.75, Trade-off & Prioritization 0.25"` for `UNI-SIT-04..06`, and canonical `mappingRaw` on `UNI-SIT-01..03, 07..08`), yielding all 4 canonical Situational dimensions.

---

## D. Authoritative Source for Every Correction

- **Primary Authoritative Source**: `edupath_ai_university_question_bank_v2.json` (repository root, `version: "UNIVERSITY_V2"`, `questionBankVersion: "2.0"`, containing all 63 questions).
- **Simulated Verification**: Running `MappingParser.parsePermissiveNumericMapping` against all 31 questions in `edupath_ai_university_question_bank_v2.json` extracts:
  - **Interest (12/12)**: `Business & Entrepreneurship`, `Communication & Media`, `Creative & Design`, `Data & Analytics`, `Engineering & Applied Technology`, `Finance & Economics`, `Health & Life Sciences`, `Law, Public Policy & Society`, `Practical, Skilled & Applied Work`, `Science & Research`, `Social & Human Services`, `Technology & Computing`.
  - **Study (10/10)**: `Structured`, `Flexible`, `Theory`, `Application`, `Independent`, `Collaborative`, `Deep Exploration`, `Efficient Completion`, `Planned`, `Adaptive Response`.
  - **Situational (4/4)**: `Analytical Decision-Making`, `Practical Action Orientation`, `Stakeholder Awareness`, `Trade-off & Prioritization`.

---

## E. Impact on the Five Scored Dimensions & `CourseFitCalculator`

Live inspection of `feature_snapshots` (`id=3`, `session_id=5` from Phase 2F-61) confirms:
1. **Interest (`interest_profile_json`)**: Currently **`{}`** because `ScoringEngineServiceImpl.parseAnswers` catches `JsonParseException` on `UNI-INT-01..14` and passes `selected = null` to `InterestScorer`.
2. **Study (`study_profile_json`)**: Currently **`{}`** because `StudyPerformanceScorer` checks `selected.getMappingRaw() != null`, which is `null` on all 9 `UNI-STU-*` rows.
3. **Situational (`situational_profile_json`)**: Currently **`{}`** because `SituationalScorer` checks `selected.getMappingRaw() != null`, which is `null` on all 8 `UNI-SIT-*` rows.
4. **RIASEC (`riasec_profile_json`)**: **Populated** (`{"A":39.36,"R":29.58,"C":60.61,"S":42.72,"E":38.46,"I":34.23}`) after `V15`.
5. **Aptitude (`aptitude_domains_json`)**: **Populated** (`Numerical Reasoning ...`, `Logical Reasoning ...`, etc.).
6. **`CourseFitCalculator.validateStudentCompleteness`**: Throws `IllegalArgumentException` whenever any of the 5 student maps is missing required dimensions — so activating any `CourseProfile` before repairing these 31 rows would fail `CourseFit` calculation.

---

## F. Proposed `V16` SQL Migration (Draft Only — Not Created)

**Filename (when approved)**: `backend/src/main/resources/db/migration/V16__repair_v2_interest_study_situational_options.sql`

```sql
-- Draft V16 structure (not yet created in db/migration/)
DROP PROCEDURE IF EXISTS repair_v2_non_personality_options;
DELIMITER //
CREATE PROCEDURE repair_v2_non_personality_options()
BEGIN
    DECLARE v_count INT DEFAULT 0;
    DECLARE v_invalid_json INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    -- Precondition: all 31 active target questions must exist
    SELECT COUNT(*) INTO v_count
    FROM questions
    WHERE active = 1
      AND question_id_code IN (
        'UNI-STU-01','UNI-STU-02','UNI-STU-03','UNI-STU-04','UNI-STU-05',
        'UNI-STU-06','UNI-STU-07','UNI-STU-08','UNI-STU-09',
        'UNI-INT-01','UNI-INT-02','UNI-INT-03','UNI-INT-04','UNI-INT-05',
        'UNI-INT-06','UNI-INT-07','UNI-INT-08','UNI-INT-09','UNI-INT-10',
        'UNI-INT-11','UNI-INT-12','UNI-INT-13','UNI-INT-14',
        'UNI-SIT-01','UNI-SIT-02','UNI-SIT-03','UNI-SIT-04',
        'UNI-SIT-05','UNI-SIT-06','UNI-SIT-07','UNI-SIT-08'
      );

    IF v_count <> 31 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'V16 precondition failed: Expected exactly 31 active target questions.';
    END IF;

    START TRANSACTION;
      -- 31 deterministic UPDATE questions SET options_json = '<canonical JSON from edupath_ai_university_question_bank_v2.json>', updated_at = NOW(6)
      -- WHERE question_id_code = '<CODE>' AND active = 1;
      -- Each followed by: IF ROW_COUNT() <> 1 THEN SIGNAL SQLSTATE '45000' ...; END IF;

      -- Post-validation: ensure 0 invalid JSON rows among all 31 targets
      SELECT COUNT(*) INTO v_invalid_json
      FROM questions
      WHERE active = 1
        AND question_id_code IN ( /* same 31 codes */ )
        AND (JSON_VALID(options_json) = 0 OR options_json NOT LIKE '%"mappingRaw"%');

      IF v_invalid_json <> 0 THEN
          SIGNAL SQLSTATE '45000'
              SET MESSAGE_TEXT = 'V16 post-validation failed: Invalid JSON or missing mappingRaw.';
      END IF;
    COMMIT;
END //
DELIMITER ;
CALL repair_v2_non_personality_options();
DROP PROCEDURE IF EXISTS repair_v2_non_personality_options;
```
*(Note: `CREATE PROCEDURE` / `DROP PROCEDURE` cause implicit DDL commits in MySQL 8 outside the `START TRANSACTION ... COMMIT` DML block; the `EXIT HANDLER` ensures any DML error inside the transaction rolls back cleanly before Flyway marks `V16` failed.)*

---

## G. Migration Safeguards

1. Pre-check `COUNT(*) = 31` for the exact 31 `question_id_code`s with `active = 1`.
2. Per-row `ROW_COUNT() <> 1` check after every `UPDATE` (aborts immediately on missing/duplicate code).
3. `DECLARE EXIT HANDLER FOR SQLEXCEPTION` rolls back the DML transaction and `RESIGNAL`s so Flyway never records partial success.
4. Post-check verifies `JSON_VALID(options_json) = 1` and presence of `"mappingRaw"` on all 31 rows before `COMMIT`.

---

## H. Test Plan (Isolated Database Before `edupath_ai`)

1. Create a disposable local MySQL schema `edupath_ai_v16_test`.
2. Run Flyway `V1`–`V16` against `edupath_ai_v16_test`.
3. Verify `flyway_schema_history` shows `V1`–`V16` `success = 1`.
4. Verify all 63 active questions pass strict JSON parsing (`JSON_VALID = 1` and Python `json.loads()`).
5. Run `ScoringEngineServiceImpl` on a full 63-answer session in test/staging and confirm `interest_profile_json`, `study_profile_json`, and `situational_profile_json` are all non-empty.
6. Drop `edupath_ai_v16_test`.

---

## I. Recovery & Rollback Plan

1. **Before running `V16` on `edupath_ai`**: Take a full logical backup (`mysqldump --single-transaction --routines --triggers edupath_ai > backup_pre_v16.sql`).
2. **If `V16` fails during Flyway execution**: `EXIT HANDLER` rolls back all 31 `UPDATE`s; inspect `flyway_schema_history`, restore `backup_pre_v16.sql` if needed, fix `V16` (if not yet applied cleanly), and run `flyway repair` only after restoring/fixing.
3. **If `V16` succeeds but a semantic issue is later found**: Never edit `V16` after Flyway applies it; restore from `backup_pre_v16.sql` or author an approved `V17` migration.

---

## J. Exact Approval Required Before Execution

Please review this investigation and explicitly approve **Phase 2F-66** to:
1. Generate `V16__repair_v2_interest_study_situational_options.sql` directly from `edupath_ai_university_question_bank_v2.json`.
2. Test `V16` on an isolated disposable MySQL schema `edupath_ai_v16_test`.
3. (Only if you also explicitly authorize applying it to `edupath_ai`) run Flyway `migrate` on `edupath_ai` after taking a pre-migration backup.
