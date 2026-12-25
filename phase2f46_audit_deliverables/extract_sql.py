import hashlib
import re

with open('C:/Users/rampa/.gemini/antigravity/brain/a8f30f79-710c-43b2-9a98-8b83ded9f161/scratch/FlywayVerificationSuite.java', 'r', encoding='utf-8') as f:
    suite_code = f.read()

# Extract from EXACT_V14_SQL to public static void main
start_marker = 'private static final String EXACT_V14_SQL ='
end_marker = 'public static void main'

start_idx = suite_code.find(start_marker)
end_idx = suite_code.find(end_marker, start_idx)

content_chunk = suite_code[start_idx + len(start_marker):end_idx].strip()
if content_chunk.endswith(';'):
    content_chunk = content_chunk[:-1].strip()

# Collect all string literals
literals = re.findall(r'"((?:\\.|[^"\\])*)"', content_chunk)
full_sql = "".join(literals).encode('utf-8').decode('unicode_escape')

sql_path = 'C:/Users/rampa/.gemini/antigravity/brain/a8f30f79-710c-43b2-9a98-8b83ded9f161/scratch/V14__clean_pilot_course_profile_provenance.sql'
with open(sql_path, 'wb') as out_f:
    out_f.write(full_sql.encode('utf-8'))

sha256 = hashlib.sha256(full_sql.encode('utf-8')).hexdigest()
print("EXTRACTION COMPLETED:")
print(f"Target SQL File: {sql_path}")
print(f"Byte count: {len(full_sql.encode('utf-8'))}")
print(f"Line count: {len(full_sql.splitlines())}")
print(f"SHA-256: {sha256}")
