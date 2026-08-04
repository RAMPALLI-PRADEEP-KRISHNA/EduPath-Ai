-- ============================================================
-- EduPath AI  —  V3 Question Bank Migration
-- Aligns the database schema with Question Bank v3 requirements.
--
-- Changes:
--   questions table  : expand category ENUM, add timing/difficulty/aptitude fields,
--                      make riasec_code nullable, add question_id_code, expand question_type ENUM
--   answers  table   : add response_time_ms and is_correct columns
--   seed data        : wipe old 60-question RIASEC Likert bank entirely
-- ============================================================

-- ─────────────────────────────────────────────────────────────
-- 1.  questions — expand category ENUM to cover all 5+1 v3 categories
-- ─────────────────────────────────────────────────────────────
ALTER TABLE questions
    MODIFY COLUMN category
        ENUM(
            'APTITUDE',
            'INTEREST',
            'PERSONALITY_RIASEC',
            'COMFORT_VS_PERFORMANCE',
            'SITUATIONAL',
            'PARENT_PRESSURE',
            'PERSONALITY'          -- kept temporarily for safe zero-downtime rollout
        ) NOT NULL;

-- ─────────────────────────────────────────────────────────────
-- 2.  questions — expand question_type ENUM
-- ─────────────────────────────────────────────────────────────
ALTER TABLE questions
    MODIFY COLUMN question_type
        ENUM('SINGLE_CHOICE', 'MCQ_SINGLE', 'SCENARIO_CHOICE') NOT NULL;

-- ─────────────────────────────────────────────────────────────
-- 3.  questions — make riasec_code nullable
--     (Interest / CVP / Situational / Parent Pressure don't map at question level)
-- ─────────────────────────────────────────────────────────────
ALTER TABLE questions
    MODIFY COLUMN riasec_code ENUM('R','I','A','S','E','C') NULL;

-- ─────────────────────────────────────────────────────────────
-- 4.  questions — add v3 fields
-- ─────────────────────────────────────────────────────────────
ALTER TABLE questions
    ADD COLUMN question_id_code        VARCHAR(20)  NULL        AFTER id,
    ADD COLUMN correct_option_index    INT          NULL        AFTER options_json,
    ADD COLUMN timing_enabled          TINYINT(1)   NOT NULL DEFAULT 0  AFTER correct_option_index,
    ADD COLUMN expected_reasoning_seconds INT        NULL        AFTER timing_enabled,
    ADD COLUMN aptitude_domain         VARCHAR(100) NULL        AFTER expected_reasoning_seconds,
    ADD COLUMN difficulty              ENUM('EASY','MEDIUM','MODERATE_HARD','HARD') NULL AFTER aptitude_domain,
    ADD INDEX idx_questions_question_id_code (question_id_code);

-- ─────────────────────────────────────────────────────────────
-- 5.  answers — add response time and correctness columns
-- ─────────────────────────────────────────────────────────────
ALTER TABLE answers
    ADD COLUMN response_time_ms  BIGINT   NULL  AFTER selected_option_index,
    ADD COLUMN is_correct        TINYINT(1) NULL AFTER response_time_ms;

-- ─────────────────────────────────────────────────────────────
-- 6.  students — add v3 marks and language preferences
-- ─────────────────────────────────────────────────────────────
ALTER TABLE students
    ADD COLUMN math_marks       INT NULL AFTER interests,
    ADD COLUMN science_marks    INT NULL AFTER math_marks,
    ADD COLUMN english_marks    INT NULL AFTER science_marks,
    ADD COLUMN preferred_language ENUM('ENGLISH', 'TELUGU') NULL AFTER english_marks;

-- ─────────────────────────────────────────────────────────────
-- 7.  quiz_sessions — add v3 scores and flags
-- ─────────────────────────────────────────────────────────────
ALTER TABLE quiz_sessions
    ADD COLUMN interest_score      DECIMAL(5,2) NULL AFTER secondary_code,
    ADD COLUMN aptitude_score      DECIMAL(5,2) NULL AFTER interest_score,
    ADD COLUMN personality_score   DECIMAL(5,2) NULL AFTER aptitude_score,
    ADD COLUMN academic_score      DECIMAL(5,2) NULL AFTER personality_score,
    ADD COLUMN rote_learning_flag  TINYINT(1)   NULL AFTER academic_score,
    ADD COLUMN inconsistent_flag   TINYINT(1)   NULL AFTER rote_learning_flag,
    ADD COLUMN career_clarity      ENUM('LOW', 'MEDIUM', 'HIGH') NULL AFTER inconsistent_flag,
    ADD COLUMN parent_pressure_classification ENUM('NORMAL_GUIDANCE', 'MODERATE_INFLUENCE', 'STRONG_PRESSURE') NULL AFTER career_clarity;

-- ─────────────────────────────────────────────────────────────
-- 8.  Remove old question seed data (60 RIASEC Likert questions)
--     Must delete answers referencing old questions first (FK constraint).
--     This is safe because we are in development — no real student data exists.
-- ─────────────────────────────────────────────────────────────
DELETE FROM answers
WHERE question_id IN (SELECT id FROM questions WHERE id BETWEEN 1 AND 60);

DELETE FROM recommendations;

DELETE FROM quiz_sessions;

DELETE FROM questions WHERE id BETWEEN 1 AND 60;
