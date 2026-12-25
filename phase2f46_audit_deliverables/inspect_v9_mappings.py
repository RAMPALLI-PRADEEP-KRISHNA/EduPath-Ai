import re
import sys

sys.stdout.reconfigure(encoding='utf-8')

with open('backend/src/main/resources/db/migration/V9__seed_v2_university_questions.sql', encoding='utf-8') as f:
    sql = f.read()

mappings = re.findall(r'"mappingRaw":\s*"([^"]+)"', sql)
print('Total mappings found in V9:', len(mappings))
print('Sample mappings across categories:')
for m in list(set(mappings))[:25]:
    print('  ', repr(m))
