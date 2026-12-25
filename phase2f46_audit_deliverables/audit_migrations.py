import os
import re

MIGRATION_DIR = r"backend\src\main\resources\db\migration"

migrations = [
    "V1__init_schema.sql",
    "V2__add_riasec_code.sql",
    "V3__v3_question_bank_migration.sql",
    "V4__feedback_driven_schema.sql",
    "V5__backend_refinement_schema.sql",
    "V6__fix_question_type_enum.sql",
    "V7__seed_v3_questions.sql",
    "V8__v2_university_schema_update.sql",
    "V9__seed_v2_university_questions.sql",
    "V10__add_course_profiles.sql",
    "V11__seed_pilot_course_profiles.sql",
    "V12__add_role_to_students.sql",
    "V13__add_v2_recommendations.sql",
    "V14__clean_pilot_course_profile_provenance.sql"
]

print("AUDITING MIGRATIONS V1 - V14\n")

for m in migrations:
    path = os.path.join(MIGRATION_DIR, m)
    if not os.path.exists(path):
        print(f"MISSING: {m}")
        continue
    with open(path, "r", encoding="utf-8") as f:
        content = f.read()

    print("=" * 80)
    print(f"FILE: {m} (Bytes: {len(content)}, Lines: {len(content.splitlines())})")
    
    # Check tables created
    creates = re.findall(r"CREATE\s+TABLE\s+(?:IF\s+NOT\s+EXISTS\s+)?`?([a-zA-Z0-9_]+)`?", content, re.IGNORECASE)
    if creates:
        print(f"  Created Tables: {creates}")
    
    # Check alters
    alters = re.findall(r"ALTER\s+TABLE\s+`?([a-zA-Z0-9_]+)`?", content, re.IGNORECASE)
    if alters:
        print(f"  Altered Tables: {list(set(alters))}")

    # Check inserts
    inserts = re.findall(r"INSERT\s+(?:INTO\s+)?`?([a-zA-Z0-9_]+)`?", content, re.IGNORECASE)
    if inserts:
        print(f"  Inserted Tables: {list(set(inserts))}")

    # Check drops
    drops = re.findall(r"DROP\s+(?:TABLE|PROCEDURE)\s+(?:IF\s+EXISTS\s+)?`?([a-zA-Z0-9_]+)`?", content, re.IGNORECASE)
    if drops:
        print(f"  Dropped: {drops}")
        
    # Check course references
    if "courses" in content.lower():
        print("  -> References 'courses'")
    if "course_profiles" in content.lower():
        print("  -> References 'course_profiles'")

