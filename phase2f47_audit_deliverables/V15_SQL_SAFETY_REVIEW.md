# V15 SQL Safety Review & Verification

**Audit Date:** 2026-11-01  
**Target Migration Proposal:** `V15__repair_v2_personality_and_mr_question_options.sql`  
**Database Engine:** MySQL 8.0 / InnoDB  
**Flyway Baseline Version:** V14

---

## 1. 48 Mapping Entries & Weight Verification

All 48 RIASEC mapping entries staged in the V15 proposal were audited character-by-character against:
- `PER_01_04 (2).md`
- `PER_05_08 (1).md`
- `PER_09_12.md`
- `edupath_ai_university_question_bank_v2.json`

### Verification Summary
- **Total Options Audited:** 48
- **Weight Split Sums:** Every pair sums to **exactly 1.0000** ($0.75 + 0.25 = 1.0$ or $0.70 + 0.30 = 1.0$ or $0.80 + 0.20 = 1.0$).
- **Mismatches:** **0**.
- **Field Completeness:** Every option JSON object contains `optionIndex`, `optionText`, and `mappingRaw`.
- **Target Question Codes:** All 13 target question codes (`UNI-PER-01` through `UNI-PER-12`, and `UNI-MR-01`) exist exactly once in the script.
- **Unrelated Rows:** Zero unrelated question rows are touched. The `WHERE` clause strictly targets `question_id_code = 'UNI-PER-...'` and `'UNI-MR-01'`.

---

## 2. UNI-MR-01 Validation

`UNI-MR-01` in the database currently contains malformed escaped double quotes:
`"\"I have a specific career path in mind...\""`
This causes Jackson to throw `JsonParseException: Unexpected character ('"' (code 34))` during `QuizSessionService.startQuiz`.

In the proposed V15 update:
- Exactly 4 options are provided with indices 0, 1, 2, 3.
- All outer escaped quotes are removed.
- Valid JSON verified with `JSON_VALID(...) = 1`.
- Deserialization verified with Jackson `ObjectMapper.readValue(...)`.

---

## 3. Migration Transaction Safety on MySQL 8.0 InnoDB

### Transactional Guarantees
- In MySQL 8.0, the `questions` table uses `ENGINE=InnoDB`.
- DML statements (`UPDATE questions ...`) are **fully transactional**.
- Flyway executes migrations inside a database transaction by default.
- If any statement fails or an assertion raises an error via `SIGNAL SQLSTATE '45000'`, MySQL rolls back the entire transaction.
- **Critical Distinction:** In MySQL, DDL statements (`CREATE TABLE`, `ALTER TABLE`) trigger implicit commits. However, DML `UPDATE` operations do not. Thus, the 13 `UPDATE` statements enjoy complete all-or-nothing atomicity.

---

## 4. Stored Procedure Assertion Logic & Hardening

In the previous draft, `V15` contained 13 standalone `UPDATE` statements without inline assertions.
To match the robust architecture demonstrated in [`V14__clean_pilot_course_profile_provenance.sql`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/backend/src/main/resources/db/migration/V14__clean_pilot_course_profile_provenance.sql), the V15 proposal is hardened with pre-validation and post-validation procedures.

### Corrected Hardened Architecture
```sql
DROP PROCEDURE IF EXISTS repair_v2_personality_and_mr_options;

DELIMITER //

CREATE PROCEDURE repair_v2_personality_and_mr_options()
BEGIN
    DECLARE v_count INT DEFAULT 0;
    DECLARE v_invalid_json INT DEFAULT 0;

    -- 1. Pre-validation: Ensure all 13 questions exist
    SELECT COUNT(*) INTO v_count
    FROM questions
    WHERE question_id_code IN (
        'UNI-PER-01','UNI-PER-02','UNI-PER-03','UNI-PER-04',
        'UNI-PER-05','UNI-PER-06','UNI-PER-07','UNI-PER-08',
        'UNI-PER-09','UNI-PER-10','UNI-PER-11','UNI-PER-12',
        'UNI-MR-01'
    );

    IF v_count <> 13 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V15 failed: Target questions missing from questions table. Aborting.';
    END IF;

    -- 2. Execute Updates with ROW_COUNT() checks
    -- (13 sequential UPDATEs on questions with ROW_COUNT() <> 1 verification)

    -- 3. Post-validation: Ensure valid JSON and mappingRaw fields present
    SELECT COUNT(*) INTO v_invalid_json
    FROM questions
    WHERE question_id_code IN (
        'UNI-PER-01','UNI-PER-02','UNI-PER-03','UNI-PER-04',
        'UNI-PER-05','UNI-PER-06','UNI-PER-07','UNI-PER-08',
        'UNI-PER-09','UNI-PER-10','UNI-PER-11','UNI-PER-12',
        'UNI-MR-01'
    ) AND (JSON_VALID(options_json) = 0 OR options_json NOT LIKE '%mappingRaw%');

    IF v_invalid_json > 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Migration V15 post-check failed: Invalid JSON or missing mappingRaw detected.';
    END IF;

END //

DELIMITER ;

CALL repair_v2_personality_and_mr_options();

DROP PROCEDURE IF EXISTS repair_v2_personality_and_mr_options;
```

---

## 5. Proper Backup and Recovery Plan (Non-Destructive)

### Pre-migration Snapshot Captured
Before applying any migration, the 13 original question records were backed up to:
[`phase2f46_audit_deliverables/backup_original_13_questions.json`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/phase2f46_audit_deliverables/backup_original_13_questions.json)

### Controlled Recovery Procedure (Without Routine Flyway Tampering)
- **Automatic Rollback:** If Flyway encounters an error during execution of `V15`, the transaction aborts automatically. Flyway records a failed migration record.
- **Standard Flyway Repair Procedure:**
  1. Investigate the failure reason in backend logs.
  2. Use official Flyway command: `mvn flyway:repair` (or Spring Boot Flyway repair hook) to align metadata if needed.
  3. **Do not routinely execute raw `DELETE FROM flyway_schema_history`** as manual deletion risks checksum desynchronization.
- **Rollback SQL Script:** If a successful migration ever needs to be reverted to the exact pre-V15 state, run an explicit reverse migration `V16__revert_personality_options.sql` that applies the captured baseline JSON from `backup_original_13_questions.json`.
