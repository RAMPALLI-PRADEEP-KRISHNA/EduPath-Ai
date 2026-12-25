import json

# 1. Load from question bank
bank = json.load(open('edupath_ai_university_question_bank_v2.json', encoding='utf-8'))
mr01_bank = [q for q in bank['questions'] if q['questionId'] == 'UNI-MR-01'][0]

print("=== UNI-MR-01 in edupath_ai_university_question_bank_v2.json ===")
print("Question Text:", mr01_bank['questionText'])
for opt in mr01_bank['options']:
    print(f"  Option {opt['optionIndex']}: {repr(opt['optionText'])} -> mappingRaw: {opt.get('mappingRaw')}")

# 2. Check proposed replacement
proposed_options = [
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

print("\n=== Proposed Replacement Verification ===")
for i in range(4):
    print(f"Option {i}: Index={proposed_options[i]['optionIndex']}, Text={proposed_options[i]['optionText']}, Mapping={proposed_options[i]['mappingRaw']}")

# Verify JSON serialization & deserialization
serialized = json.dumps(proposed_options)
parsed = json.loads(serialized)
assert len(parsed) == 4, "Length mismatch"
print("JSON is 100% valid and verified.")
