import os
import re

for root, dirs, files in os.walk(r'backend\src\test\java'):
    for f in files:
        if f.endswith('.java') and f != 'ScorerImplementationTest.java':
            p = os.path.join(root, f)
            with open(p, 'r', encoding='utf-8') as fh:
                content = fh.read()
                matches = re.findall(r'[\s(,]\\"', content)
                if matches:
                    print(f'Possible issue in {p}: {len(matches)} matches')
print("Scan complete.")
