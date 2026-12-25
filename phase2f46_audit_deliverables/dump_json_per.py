import json
import sys

# Set stdout encoding
sys.stdout.reconfigure(encoding='utf-8')

data = json.load(open('edupath_ai_university_question_bank_v2.json', encoding='utf-8'))
questions = {q['questionId']: q for q in data['questions'] if q['questionId'].startswith('UNI-PER')}

for qid in sorted(questions.keys()):
    q = questions[qid]
    print(f"=== {qid} ===")
    for opt in q['options']:
        print(f"  Option {opt['optionIndex']}: {opt['optionText'][:50]}... | mappingRaw: {opt.get('mappingRaw')}")
