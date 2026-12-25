# Phase 2F-65 (Steps 65.3–65.5): `V16` Creation & Isolated Test Database Verification Report

**Date**: December 25, 2026  
**Status**: `V16` Created & Verified on Isolated `edupath_ai_v16_test` — **Live `edupath_ai` Remains at `V15` (Untouched)**

---

## 1. Status Table

| Task | Status | Evidence |
| :--- | :--- | :--- |
| **Step 65.3: Create `V16` Migration File** | COMPLETE | Created `backend/src/main/resources/db/migration/V16__repair_v2_non_personality_question_options.sql` (`46,471` bytes, `31` updates) directly from `edupath_ai_university_question_bank_v2.json`. |
| **Step 65.4a: Isolated Flyway `V1`–`V16` Execution** | PASS | Executed Spring Boot + Flyway against disposable `edupath_ai_v16_test`; `16/16` migrations `success = 1` (`latest = V16`). |
| **Step 65.4b: 63-Question JSON & `mappingRaw` Audit** | PASS | All `63/63` active questions in `edupath_ai_v16_test` passed `json.loads()`, 4 options each, `0` invalid or missing `mappingRaw`. |
| **Step 65.4c: Full 63-Question Scoring & `FeatureSnapshot` V2** | PASS | Submitted live 63-question session (`HTTP 200`, `SCORED`); `FeatureSnapshot` populated all 5 dimensions (`interest_profile_json`, `aptitude_domains_json`, `riasec_profile_json`, `study_profile_json`, `situational_profile_json`). |
| **Step 65.4d: Disposable DB Cleanup & Live DB Isolation** | VERIFIED | `DROP DATABASE IF EXISTS edupath_ai_v16_test` executed; `edupath_ai.flyway_schema_history` confirmed still at `installed_rank = 15` (`V15`). |

---

## 2. `V16` Migration Summary & Safeguards

- **File**: `backend/src/main/resources/db/migration/V16__repair_v2_non_personality_question_options.sql`
- **Target Scope**: Updates **only** `options_json` and `updated_at = NOW(6)` for the exact 31 active `question_id_code`s (`UNI-STU-01..09`, `UNI-INT-01..14`, `UNI-SIT-01..08`). Does **not** touch `question_text`, `category`, `UNI-PER-*`, `UNI-MR-*`, `UNI-APT-*`, `UNI-EI-*`, or `V1`–`V15`.
- **Safeguards**:
  1. Precondition check asserts `COUNT(*) = 31` for all 31 active `question_id_code`s before any update.
  2. `DECLARE EXIT HANDLER FOR SQLEXCEPTION` executes `ROLLBACK; RESIGNAL;` on any SQL error inside `START TRANSACTION ... COMMIT`.
  3. Every `UPDATE` verifies `ROW_COUNT() = 1` or aborts via `SIGNAL SQLSTATE '45000'`.
  4. Post-validation asserts `JSON_VALID(options_json) = 1`, `JSON_LENGTH(options_json) = 4`, and `"mappingRaw"` presence across all 31 target rows before `COMMIT`.

---

## 3. Isolated Test Database Results (`edupath_ai_v16_test`)

- **Flyway History**: `16` rows, all `success = 1`, latest = `V16`.
- **Active Questions Check**: `63` active questions, `invalid_or_missing_mappingRaw = 0`.
- **Live 63-Question Submission (`http://localhost:8081`)**:
  - `POST /api/v1/quiz-sessions/2/submit` -> `HTTP 200`, `status = SCORED`, `answeredCount = 63`.
  - **`feature_snapshots` (session `2`)**:
    - `interest_profile_json`: populated (`9` dimensions triggered by `i % 4` selection pattern across the 12 canonical Interest dimensions).
    - `aptitude_domains_json`: populated (`12` entries).
    - `riasec_profile_json`: populated (`6` dimensions: `A, R, C, S, E, I`).
    - `study_profile_json`: populated (`10` dimensions / all 5 opposing pairs).
    - `situational_profile_json`: populated (`4` canonical dimensions).

---

## 4. Commands Executed & Exit Codes

- `python "...\generate_v16_migration.py"` -> Exit code `0` (`46,471` bytes, `31` updates).
- `python -c "... CREATE DATABASE edupath_ai_v16_test ..."` -> Exit code `0` (`edupath_ai max_rank= 15`).
- `powershell -ExecutionPolicy Bypass -File "...\start_v16_test_boot.ps1"` (port `8081`, `SPRING_DATASOURCE_URL` -> `edupath_ai_v16_test`) -> Started cleanly and applied `V1`–`V16`.
- `python "...\verify_v16_test_db.py"` -> Exit code `0` (`V16` verified, `FeatureSnapshot` 5-dimension output verified, `Live edupath_ai Flyway max_rank=15, max_ver=V15`).
- `python -c "... DROP DATABASE IF EXISTS edupath_ai_v16_test ..."` -> Exit code `0` (`Dropped edupath_ai_v16_test; live edupath_ai max_rank= 15`).

---

## 5. Rollback & Recovery Plan for Live Execution

1. **Pre-Migration Backup**:
   ```cmd
   mysqldump -h 127.0.0.1 -u root -p --single-transaction --routines --triggers edupath_ai > backup_pre_v16.sql
   ```
2. **Failure Recovery**: If `V16` fails on `edupath_ai`, the `EXIT HANDLER` rolls back all DML updates. Restore from `backup_pre_v16.sql` if needed, resolve any precondition issue, and run `flyway repair` before retrying.
3. **Immutability Rule**: Never edit `V16` after Flyway successfully records it on `edupath_ai`.

---

## 6. Guardrail Confirmation & Next Approval Checkpoint

- `edupath_ai` (main database) was **not** modified and remains at **`V15`**.
- `V1`–`V15` were **not** modified; no `CourseProfile`s were activated (`5` pilot profiles remain `REVIEW`); frozen `CourseFit` weights (`0.30 / 0.25 / 0.20 / 0.15 / 0.10`) were **not** modified.
- **STOPPING HERE**: Awaiting your explicit approval before executing `V16` against the main `edupath_ai` database.
