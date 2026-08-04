import json
import os

with open('../edupath_ai_question_bank_v3.json', 'r', encoding='utf-8') as f:
    data = json.load(f)

questions = data.get('questions', {})

sql = """-- ============================================================
-- EduPath AI — Official Question Seed  (Question Bank v3)
-- assessmentVersion: "3.0"
--
-- This file is a Flyway repeatable migration (R__ prefix).
-- It runs every time Flyway detects a checksum change.
-- All questions are upserted using ON DUPLICATE KEY UPDATE.
-- ============================================================

INSERT INTO questions
    (id, question_id_code, question_text, question_order, question_type, category,
     riasec_code, correct_option_index, timing_enabled, expected_reasoning_seconds,
     aptitude_domain, difficulty, options_json, active, created_at, updated_at)
VALUES
"""

values = []
id_counter = 101

def escape_sql(text):
    if text is None:
        return 'NULL'
    return "'" + str(text).replace("'", "''") + "'"

for cat_key, cat_name in [
    ('aptitude', 'APTITUDE'),
    ('interest', 'INTEREST'),
    ('personalityRiasec', 'PERSONALITY_RIASEC'),
    ('comfortVsPerformance', 'COMFORT_VS_PERFORMANCE'),
    ('situational', 'SITUATIONAL')
]:
    for q in questions.get(cat_key, []):
        q_id_code = q.get('questionId')
        q_text = q.get('questionText', '')
        if q_text is None:
            q_text = ''
        q_type = q.get('responseType', 'SCENARIO_CHOICE')
        
        correct_option_index = q.get('correctOptionIndex')
        if correct_option_index is None:
            correct_option_index = 'NULL'
            
        timing_enabled = 1 if q.get('timingEnabled') else 0
        
        expected_reasoning_seconds = q.get('expectedReasoningSeconds')
        if expected_reasoning_seconds is None:
            expected_reasoning_seconds = 'NULL'
            
        aptitude_domain = escape_sql(q.get('aptitudeDomain'))
        difficulty = escape_sql(q.get('difficulty'))
        
        options = q.get('options', [])
        options_json = escape_sql(json.dumps(options))
        
        val = f"    ({id_counter}, {escape_sql(q_id_code)}, {escape_sql(q_text)}, {id_counter}, {escape_sql(q_type)}, {escape_sql(cat_name)}, NULL, {correct_option_index}, {timing_enabled}, {expected_reasoning_seconds}, {aptitude_domain}, {difficulty}, {options_json}, 1, NOW(6), NOW(6))"
        values.append(val)
        id_counter += 1

sql += ",\n".join(values)
sql += """
ON DUPLICATE KEY UPDATE
    question_id_code             = VALUES(question_id_code),
    question_text                = VALUES(question_text),
    question_order               = VALUES(question_order),
    question_type                = VALUES(question_type),
    category                     = VALUES(category),
    riasec_code                  = VALUES(riasec_code),
    correct_option_index         = VALUES(correct_option_index),
    timing_enabled               = VALUES(timing_enabled),
    expected_reasoning_seconds   = VALUES(expected_reasoning_seconds),
    aptitude_domain              = VALUES(aptitude_domain),
    difficulty                   = VALUES(difficulty),
    options_json                 = VALUES(options_json),
    active                       = VALUES(active),
    updated_at                   = NOW(6);
"""

out_path = 'src/main/resources/db/migration/V7__seed_v3_questions.sql'
with open(out_path, 'w', encoding='utf-8') as f:
    f.write(sql)
print(f"Generated {len(values)} questions and saved to {out_path}.")
