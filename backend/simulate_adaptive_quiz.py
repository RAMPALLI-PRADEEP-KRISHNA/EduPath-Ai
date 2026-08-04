import requests
import json
import random

BASE_URL = "http://localhost:8080/api/v1"
EMAIL = f"simulate_{random.randint(1000,9999)}@test.com"
PASSWORD = "TestPass123!"

session = requests.Session()

def print_header(title):
    print("\n" + "="*50)
    print(title)
    print("="*50)

# 1. Register & Login
print_header("1. Registration & Login")
reg_payload = {
    "email": EMAIL,
    "password": PASSWORD,
    "fullName": "Adaptive Tester",
    "currentClass": 10,
    "board": "CBSE",
    "state": "Karnataka"
}
res = session.post(f"{BASE_URL}/auth/register", json=reg_payload)
print(f"Register: {res.status_code}")

log_payload = {"email": EMAIL, "password": PASSWORD}
res = session.post(f"{BASE_URL}/auth/login", json=log_payload)
token = res.json()["accessToken"]
session.headers.update({"Authorization": f"Bearer {token}"})
print(f"Login: {res.status_code} - Token Received")

# 2. Start Quiz Session
print_header("2. Start Quiz Session")
res = session.post(f"{BASE_URL}/quiz-sessions")
session_data = res.json()
session_id = session_data["id"]
print(f"Session Created: ID {session_id}")

scores = {"R": 0, "I": 0, "A": 0, "S": 0, "E": 0, "C": 0}
category_counts = {"R": 0, "I": 0, "A": 0, "S": 0, "E": 0, "C": 0}
previous_categories = []

for q_num in range(1, 61):
    res = session.get(f"{BASE_URL}/quiz-sessions/{session_id}/next-question")
    if res.status_code != 200:
        print(f"Error fetching question {q_num}: {res.status_code} {res.text}")
        break
        
    question = res.json()
    if not question:
        print("No more questions returned!")
        break
        
    q_id = question["id"]
    category = question["riasecCode"] # E.g., R, I, A, S, E, C
    
    phase = "Baseline" if q_num <= 12 else "Adaptive"
    
    if q_num <= 15:
        print(f"\n--- Question {q_num} ---")
        print(f"Phase: {phase}")
        print(f"Question ID: {q_id} | Category: {category}")
        print(f"Current Scores: {scores}")
        
        if phase == "Adaptive":
            # Sort scores
            sorted_scores = sorted(scores.items(), key=lambda x: x[1], reverse=True)
            print(f"Ranked Categories: {[(k, v) for k, v in sorted_scores if category_counts[k] < 10]}")
            
            # Identify if streak prevention occurred
            expected_best = None
            for cat, _ in sorted_scores:
                if category_counts[cat] < 10:
                    expected_best = cat
                    break
                    
            if len(previous_categories) >= 2 and previous_categories[-1] == expected_best and previous_categories[-2] == expected_best:
                print("Streak Prevention triggered! Algorithm skipped #1 category to avoid 3 in a row.")
            
            print(f"Selected Category: {category}")
    elif q_num == 16:
        print("\n... Continuing automatically to question 60 ...")
    
    # Simulate a realistic answer. Higher score (e.g. 4 or 5) for categories the user likes
    # Let's heavily favor 'R' and 'I'
    if category in ['R', 'I']:
        ans_idx = random.choice([3, 4]) # high scores
    else:
        ans_idx = random.choice([0, 1]) # low scores
        
    ans_payload = {
        "answers": [
            {
                "questionId": q_id,
                "selectedOptionIndex": ans_idx
            }
        ]
    }
    
    res = session.post(f"{BASE_URL}/quiz-sessions/{session_id}/answers", json=ans_payload)
    if res.status_code != 200:
        print(f"Failed to submit answer: {res.text}")
        
    # Update our manual tracking
    scores[category] += ans_idx
    category_counts[category] += 1
    previous_categories.append(category)

print_header("Submit Quiz")
res = session.post(f"{BASE_URL}/quiz-sessions/{session_id}/submit")
print(f"Submit Status: {res.status_code}")

print_header("Generate Recommendations")
res = session.get(f"{BASE_URL}/recommendations/{session_id}")
recs = res.json()
for r in recs:
    print(f"[{r['recommendationType']}] {r['title']} (Score: {r['matchScore']}) - {r['code']}")

print_header("Dashboard")
res = session.get(f"{BASE_URL}/dashboard")
dashboard = res.json()

print(f"Student: {dashboard['student']['email']}")
print("Latest Session:")
qs = dashboard['latestQuizSession']
print(f"  Primary Code: {qs['primaryCode']}")
print(f"  Secondary Code: {qs['secondaryCode']}")
print(f"  Final Scores: R={qs['scoreR']}, I={qs['scoreI']}, A={qs['scoreA']}, S={qs['scoreS']}, E={qs['scoreE']}, C={qs['scoreC']}")
print(f"  Answered Count: {qs['answeredCount']}")
print("Top Recommendations:")
for r in dashboard['topRecommendations']:
    print(f"  - {r['title']} ({r['code']})")
