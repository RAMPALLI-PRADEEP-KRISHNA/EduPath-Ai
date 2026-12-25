import json

# Load manifest
manifest = json.load(open('C:/Users/rampa/.gemini/antigravity/brain/a8f30f79-710c-43b2-9a98-8b83ded9f161/scratch/riasec_manifest_48.json', encoding='utf-8'))

# Group by questionId
by_qid = {}
for item in manifest:
    qid = item['questionId']
    if qid not in by_qid:
        by_qid[qid] = []
    by_qid[qid].append(item)

# Build SQL statements
sql_lines = []
sql_lines.append("-- ============================================================================")
sql_lines.append("-- Flyway Migration: V15__repair_v2_personality_and_mr_question_options.sql")
sql_lines.append("-- Purpose: Repair missing mappingRaw on UNI-PER-01..12 and repair malformed")
sql_lines.append("--          double-quote JSON on UNI-MR-01.")
sql_lines.append("-- Author: EduPath AI Phase 2F-45 Repair Design")
sql_lines.append("-- ============================================================================")
sql_lines.append("")

for qid in sorted(by_qid.keys()):
    options = by_qid[qid]
    opts_json_obj = []
    for opt in options:
        opts_json_obj.append({
            "optionIndex": opt["optionIndex"],
            "optionText": opt["optionText"],
            "mappingRaw": opt["canonicalMappingRaw"]
        })
    json_str = json.dumps(opts_json_obj, ensure_ascii=False)
    # Verify valid JSON
    json.loads(json_str)

    # Escape for SQL single quotes: ' -> ''
    sql_escaped_json = json_str.replace("'", "''")

    sql_lines.append(f"-- ----------------------------------------------------------------------------")
    sql_lines.append(f"-- Repair {qid} options_json (adds verified canonical RIASEC mappings)")
    sql_lines.append(f"-- ----------------------------------------------------------------------------")
    sql_lines.append(f"UPDATE questions")
    sql_lines.append(f"SET options_json = '{sql_escaped_json}',")
    sql_lines.append(f"    updated_at = NOW(6)")
    sql_lines.append(f"WHERE question_id_code = '{qid}';")
    sql_lines.append("")

# Now add UNI-MR-01
mr01_options = [
    {
        "optionIndex": 0,
        "optionText": "I have a specific career path in mind and I'm here to find roles that match it.",
        "mappingRaw": "HIGH_CLARITY_SPECIFIC"
    },
    {
        "optionIndex": 1,
        "optionText": "I've narrowed it down to a couple of distinct fields and I'm actively comparing them.",
        "mappingRaw": "MODERATE_CLARITY_NARROWED"
    },
    {
        "optionIndex": 2,
        "optionText": "I have a broad sense of my interests, but I'm exploring all open opportunities.",
        "mappingRaw": "BROAD_CLARITY_EXPLORATORY"
    },
    {
        "optionIndex": 3,
        "optionText": "I'm keeping my options completely open and seeing what catches my attention.",
        "mappingRaw": "LOW_CLARITY_OPEN"
    }
]
mr01_json = json.dumps(mr01_options, ensure_ascii=False)
json.loads(mr01_json) # verify
mr01_escaped = mr01_json.replace("'", "''")

sql_lines.append(f"-- ----------------------------------------------------------------------------")
sql_lines.append(f"-- Repair UNI-MR-01 options_json (removes malformed escaped double quotes)")
sql_lines.append(f"-- ----------------------------------------------------------------------------")
sql_lines.append(f"UPDATE questions")
sql_lines.append(f"SET options_json = '{mr01_escaped}',")
sql_lines.append(f"    updated_at = NOW(6)")
sql_lines.append(f"WHERE question_id_code = 'UNI-MR-01';")
sql_lines.append("")

output_sql = "\n".join(sql_lines)
with open('C:/Users/rampa/.gemini/antigravity/brain/a8f30f79-710c-43b2-9a98-8b83ded9f161/scratch/V15__repair_v2_personality_and_mr_question_options.sql', 'w', encoding='utf-8') as f:
    f.write(output_sql)

print(f"SQL generated successfully. Length: {len(output_sql)} characters.")
