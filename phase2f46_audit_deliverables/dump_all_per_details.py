import json
import sys

sys.stdout.reconfigure(encoding='utf-8')

data = json.load(open('edupath_ai_university_question_bank_v2.json', encoding='utf-8'))
questions = {q['questionId']: q for q in data['questions'] if q['questionId'].startswith('UNI-PER')}

results = []
for qid in sorted(questions.keys()):
    q = questions[qid]
    item = {
        "questionId": qid,
        "questionText": q["questionText"],
        "options": []
    }
    for opt in q["options"]:
        item["options"].append({
            "optionIndex": opt["optionIndex"],
            "optionText": opt["optionText"],
            "mappingRaw": opt.get("mappingRaw")
        })
    results.append(item)

print(json.dumps(results, indent=2, ensure_ascii=False))
