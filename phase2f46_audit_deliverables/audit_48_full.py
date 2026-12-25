import json
import re

# Load JSON bank
bank = json.load(open('edupath_ai_university_question_bank_v2.json', encoding='utf-8'))
json_per = {q['questionId']: q for q in bank['questions'] if q['questionId'].startswith('UNI-PER')}

# Load V9 SQL
with open('backend/src/main/resources/db/migration/V9__seed_v2_university_questions.sql', encoding='utf-8') as f:
    v9_sql = f.read()

# Extract V9 options_json for each UNI-PER
v9_per = {}
for qid in json_per.keys():
    pattern = rf"\('{qid}',\s*'(?:[^']|'')*',\s*\d+,\s*'SCENARIO_CHOICE',\s*'PERSONALITY_RIASEC',\s*'((?:[^']|'')*)'"
    match = re.search(pattern, v9_sql)
    if match:
        raw_json = match.group(1).replace("''", "'")
        v9_per[qid] = json.loads(raw_json)
    else:
        print(f"FAILED to match V9 for {qid}")

# Load Markdown files
md_files = [
    ('PER_01_04 (2).md', ['UNI-PER-01', 'UNI-PER-02', 'UNI-PER-03', 'UNI-PER-04']),
    ('PER_05_08 (1).md', ['UNI-PER-05', 'UNI-PER-06', 'UNI-PER-07', 'UNI-PER-08']),
    ('PER_09_12.md', ['UNI-PER-09', 'UNI-PER-10', 'UNI-PER-11', 'UNI-PER-12'])
]

md_texts = {}
for fname, qids in md_files:
    content = open(fname, encoding='utf-8').read()
    for qid in qids:
        short_id = qid.replace('UNI-', '') # e.g. PER-01
        # Match "## PER-01 (" specifically
        sec_pattern = rf"^## {short_id}\s*\(.*?\).*?\n(.*?)(?=^## PER-|\n# QUALITY|\Z)"
        sec_match = re.search(sec_pattern, content, re.MULTILINE | re.DOTALL)
        if not sec_match:
            print(f"FAILED to match section for {qid} in {fname}")
            continue
        sec = sec_match.group(1)

        opts = {}
        for letter in ['A', 'B', 'C', 'D']:
            opt_pat = rf"\*\*{letter}\.\*\*\s*(.*?)(?=\n\n\*\*[A-D]\.\*\*|\n\n\*\*Hidden Mapping|\Z)"
            opt_m = re.search(opt_pat, sec, re.DOTALL)
            if opt_m:
                opts[letter] = opt_m.group(1).strip()
            else:
                print(f"FAILED option {letter} for {qid}")

        map_pat = rf"\*\*Hidden Mapping:\*\*\s*(.*?)(?=\n\n|\n---|\Z)"
        map_m = re.search(map_pat, sec, re.DOTALL)
        mappings = {}
        if map_m:
            for line in map_m.group(1).strip().split('\n'):
                line = line.strip()
                if '→' in line:
                    l, m = line.split('→')
                    mappings[l.strip()] = m.strip()
        md_texts[qid] = {'options': opts, 'mappings': mappings}

# Compare and build canonical manifest
letters = ['A', 'B', 'C', 'D']
manifest = []
mismatches = []
checked_count = 0

for qid in sorted(json_per.keys()):
    q_json = json_per[qid]
    q_v9 = v9_per.get(qid, [])
    q_md = md_texts.get(qid, {'options': {}, 'mappings': {}})

    for idx in range(4):
        checked_count += 1
        letter = letters[idx]
        
        # 1. Text from JSON
        t_json = q_json['options'][idx]['optionText'].strip()
        # 2. Text from V9
        t_v9 = q_v9[idx]['optionText'].strip() if idx < len(q_v9) else ""
        # 3. Text from Markdown
        t_md = q_md['options'].get(letter, '').strip()

        # Compare texts
        def norm(s):
            return s.replace('—', '--').replace('–', '--').replace('\u2014', '--').replace(' \n', ' ').replace('\n', ' ')

        if norm(t_json) != norm(t_v9):
            mismatches.append(f"{qid} Opt {idx}: JSON vs V9 text mismatch:\n  JSON: {t_json}\n  V9:   {t_v9}")
        if norm(t_json) != norm(t_md):
            mismatches.append(f"{qid} Opt {idx}: JSON vs MD text mismatch:\n  JSON: {t_json}\n  MD:   {t_md}")

        # Mapping verification
        raw_mapping = q_md['mappings'].get(letter, '')
        parts = [p.strip() for p in raw_mapping.split(',')]
        dims = {}
        for p in parts:
            d, w = p.split()
            dims[d] = float(w)

        weight_sum = sum(dims.values())
        if abs(weight_sum - 1.0) > 0.0001:
            mismatches.append(f"{qid} Opt {idx}: weight sum != 1.0 ({weight_sum})")

        canonical_pipe = " | ".join([f"{d}: {w:.2f}" for d, w in dims.items()])

        manifest.append({
            "questionId": qid,
            "optionIndex": idx,
            "optionLetter": letter,
            "fullOptionText": t_json, # Exact full text
            "rawMarkdownMapping": raw_mapping,
            "canonicalMappingRaw": canonical_pipe,
            "dimensions": list(dims.keys()),
            "weights": dims,
            "weightSum": round(weight_sum, 4),
            "textPreservedExactAcrossJsonAndV9": (norm(t_json) == norm(t_v9))
        })

print(f"Total options audited: {checked_count}")
print(f"Total mismatches: {len(mismatches)}")
for m in mismatches:
    print("MISMATCH:", m)

with open('C:/Users/rampa/.gemini/antigravity/brain/a8f30f79-710c-43b2-9a98-8b83ded9f161/scratch/full_48_audit_manifest.json', 'w', encoding='utf-8') as f:
    json.dump(manifest, f, indent=2, ensure_ascii=False)
