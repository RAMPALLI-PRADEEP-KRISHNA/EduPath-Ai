import json

# Authoritative source files and line ranges:
# PER_01_04 (2).md
# PER_05_08 (1).md
# PER_09_12.md

source_refs = {
    "UNI-PER-01": {"file": "PER_01_04 (2).md", "lines": [19, 20, 21, 22]},
    "UNI-PER-02": {"file": "PER_01_04 (2).md", "lines": [39, 40, 41, 42]},
    "UNI-PER-03": {"file": "PER_01_04 (2).md", "lines": [59, 60, 61, 62]},
    "UNI-PER-04": {"file": "PER_01_04 (2).md", "lines": [81, 82, 83, 84]},
    "UNI-PER-05": {"file": "PER_05_08 (1).md", "lines": [19, 20, 21, 22]},
    "UNI-PER-06": {"file": "PER_05_08 (1).md", "lines": [39, 40, 41, 42]},
    "UNI-PER-07": {"file": "PER_05_08 (1).md", "lines": [59, 60, 61, 62]},
    "UNI-PER-08": {"file": "PER_05_08 (1).md", "lines": [79, 80, 81, 82]},
    "UNI-PER-09": {"file": "PER_09_12.md", "lines": [19, 20, 21, 22]},
    "UNI-PER-10": {"file": "PER_09_12.md", "lines": [39, 40, 41, 42]},
    "UNI-PER-11": {"file": "PER_09_12.md", "lines": [59, 60, 61, 62]},
    "UNI-PER-12": {"file": "PER_09_12.md", "lines": [79, 80, 81, 82]},
}

data = json.load(open('edupath_ai_university_question_bank_v2.json', encoding='utf-8'))
questions = {q['questionId']: q for q in data['questions'] if q['questionId'].startswith('UNI-PER')}

manifest = []
validation_errors = []

for qid in sorted(questions.keys()):
    q = questions[qid]
    ref_info = source_refs[qid]
    for opt_idx, opt in enumerate(q['options']):
        raw = opt.get('mappingRaw', '').replace('→ ', '').strip()
        # Parse dims and weights
        # Format is "R 0.75, C 0.25"
        parts = [p.strip() for p in raw.split(',')]
        dims = {}
        total_weight = 0.0
        for p in parts:
            d, w = p.split(' ')
            w_float = float(w)
            dims[d] = w_float
            total_weight += w_float

        if abs(total_weight - 1.0) > 0.0001:
            validation_errors.append(f"{qid} opt {opt_idx}: sum is {total_weight}")

        # Canonical standard mappingRaw representation: "R: 0.75 | C: 0.25"
        canonical_pipe = " | ".join([f"{d}: {w:.2f}" for d, w in dims.items()])

        entry = {
            "questionId": qid,
            "optionIndex": opt_idx,
            "optionText": opt['optionText'],
            "sourceMappingRaw": opt.get('mappingRaw'),
            "canonicalMappingRaw": canonical_pipe,
            "riasecDimensions": list(dims.keys()),
            "weights": dims,
            "weightSum": round(total_weight, 4),
            "sourceFile": ref_info["file"],
            "sourceLine": ref_info["lines"][opt_idx]
        }
        manifest.append(entry)

print(f"Total options processed: {len(manifest)}")
print(f"Validation errors: {validation_errors}")

with open('C:/Users/rampa/.gemini/antigravity/brain/a8f30f79-710c-43b2-9a98-8b83ded9f161/scratch/riasec_manifest_48.json', 'w', encoding='utf-8') as f:
    json.dump(manifest, f, indent=2, ensure_ascii=False)
