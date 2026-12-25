import requests
import json
import time

BASE_URL = "http://localhost:8080/api/v1"

def print_step(name):
    print(f"\n==============================================")
    print(f"STEP: {name}")
    print(f"==============================================")

def main():
    print("=== EduPath AI Final Stabilisation E2E Test ===")
    
    email = "stable_test_user@example.com"
    password = "Password123!"

    print(f"\n1. Registering User ({email})...")
    # 1. Register
    print_step("Register")
    res = requests.post(f"{BASE_URL}/auth/register", json={
        "email": email,
        "password": password,
        "fullName": "E2E Test User",
        "currentClass": 10,
        "board": "CBSE",
        "state": "MH"
    })
    res.raise_for_status()
    print("Register OK")

    # 2. Login
    print_step("Login")
    res = requests.post(f"{BASE_URL}/auth/login", json={
        "email": email,
        "password": password
    })
    res.raise_for_status()
    token = res.json()["accessToken"]
    headers = {"Authorization": f"Bearer {token}"}
    print("Login OK")

    # 3. Profile Update
    print_step("Profile Update")
    res = requests.put(f"{BASE_URL}/students/me", headers=headers, json={
        "fullName": "E2E Test User Updated",
        "currentClass": 11,
        "board": "ICSE",
        "state": "MH",
        "gender": "PREFER_NOT_TO_SAY"
    })
    res.raise_for_status()
    print("Profile Update OK")

    # 4. Profile GET
    print_step("Profile Refresh")
    res = requests.get(f"{BASE_URL}/students/me", headers=headers)
    res.raise_for_status()
    assert res.json()["fullName"] == "E2E Test User Updated"
    print("Profile GET OK")

    # 5. Start Assessment
    print_step("Start Assessment")
    res = requests.post(f"{BASE_URL}/quiz-sessions", headers=headers)
    res.raise_for_status()
    session_id = res.json()["id"]
    print(f"Quiz started. Session ID: {session_id}")

    # 6. Answer Questions
    print_step("Answering Questions")
    count = 0
    while True:
        res = requests.get(f"{BASE_URL}/quiz-sessions/{session_id}/next-question", headers=headers)
        if res.status_code != 200:
            print(f"Error fetching next question: {res.status_code} {res.text}")
            res.raise_for_status()
        if not res.text:
            print("No more questions!")
            break
        q = res.json()
        print(f"Answering Q: {q.get('questionText', '')[:30]}...")
        
        # answer it
        res = requests.post(f"{BASE_URL}/quiz-sessions/{session_id}/answers", headers=headers, json={
            "answers": [{
                "questionId": q["id"],
                "selectedOptionIndex": 0,
                "responseTimeMs": 5000
            }]
        })
        res.raise_for_status()
        count += 1
        if count > 60:
            print("Answered more than 60, stopping to prevent infinite loop.")
            break
    print(f"Total answered: {count}")

    # 7. Submit Quiz
    print_step("Submit Quiz")
    res = requests.post(f"{BASE_URL}/quiz-sessions/{session_id}/submit", headers=headers)
    res.raise_for_status()
    print("Submit OK")

    # 8. Dashboard
    print_step("Dashboard")
    res = requests.get(f"{BASE_URL}/dashboard", headers=headers)
    res.raise_for_status()
    print("Dashboard OK")
    
    # 9. DNA Report
    print_step("DNA Report")
    res = requests.get(f"{BASE_URL}/recommendations/{session_id}", headers=headers)
    res.raise_for_status()
    print(f"Recommendations found: {len(res.json())}")

    # 10. Feedback
    print_step("Feedback")
    res = requests.post(f"{BASE_URL}/feedback/submit/{session_id}", headers=headers, json={
        "chosenCourse": "Science",
        "actualSelectedCourse": "Science",
        "satisfactionRating": 5,
        "recommendationHelpfulness": 5,
        "feedbackText": "Very helpful",
        "topRecommendationsJson": "[]"
    })
    res.raise_for_status()
    print("Feedback OK")

    # 11. Feedback Duplicate Check
    print_step("Feedback Duplicate Check")
    res = requests.post(f"{BASE_URL}/feedback/submit/{session_id}", headers=headers, json={
        "chosenCourse": "Science"
    })
    if res.status_code == 409:
        print("Got 409 Conflict as expected!")
    else:
        print(f"Unexpected status: {res.status_code}")
        res.raise_for_status()

    print("\n✅ END-TO-END WORKFLOW SUCCESSFUL")

if __name__ == '__main__':
    main()
