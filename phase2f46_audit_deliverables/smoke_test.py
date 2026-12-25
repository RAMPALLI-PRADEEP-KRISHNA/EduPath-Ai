import json
import urllib.request
import urllib.error
import sys

BASE_URL = "http://127.0.0.1:8080"

def http_request(method, path, body=None, token=None):
    url = f"{BASE_URL}{path}"
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = f"Bearer {token}"
    data = json.dumps(body).encode('utf-8') if body is not None else None
    req = urllib.request.Request(url, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req) as resp:
            status = resp.status
            resp_body = resp.read().decode('utf-8')
            try:
                parsed = json.loads(resp_body)
            except Exception:
                parsed = resp_body
            return status, parsed
    except urllib.error.HTTPError as e:
        err_body = e.read().decode('utf-8')
        try:
            parsed = json.loads(err_body)
        except Exception:
            parsed = err_body
        return e.code, parsed

def run():
    print("=== EduPath AI Phase 2F-43 Backend Smoke Test ===")
    
    # 1. Health endpoint
    status, res = http_request("GET", "/api/v1/auth/test")
    print(f"[Step 1] GET /api/v1/auth/test -> HTTP {status}: {res}")
    assert status == 200, f"Expected 200, got {status}"
    assert "Backend Working Successfully" in str(res), f"Unexpected response: {res}"

    # 2. Unauthorized checks
    status, res = http_request("GET", "/api/admin/course-profiles/active")
    print(f"[Step 2a] GET /api/admin/course-profiles/active (no auth) -> HTTP {status}")
    assert status == 401, f"Expected 401, got {status}"

    status, res = http_request("GET", "/api/v1/students/me")
    print(f"[Step 2b] GET /api/v1/students/me (no auth) -> HTTP {status}")
    assert status == 401, f"Expected 401, got {status}"

    # 3. Student Registration
    email = "smoke_student_2f43@example.com"
    password = "Password123!"
    reg_payload = {
        "email": email,
        "password": password,
        "fullName": "Smoke Test Student",
        "currentClass": 12,
        "board": "CBSE",
        "state": "Maharashtra"
    }
    status, res = http_request("POST", "/api/v1/auth/register", body=reg_payload)
    print(f"[Step 3] POST /api/v1/auth/register -> HTTP {status}")
    if status not in (200, 201):
        print(f"Registration response: {res}")
        if status == 400 and "already exists" in str(res):
            print("Student already exists, proceeding to login...")
        else:
            raise RuntimeError(f"Registration failed: HTTP {status} {res}")
    else:
        print("Registration successful!")

    # 4. Student Login
    login_payload = {
        "email": email,
        "password": password
    }
    status, res = http_request("POST", "/api/v1/auth/login", body=login_payload)
    print(f"[Step 4] POST /api/v1/auth/login -> HTTP {status}")
    assert status == 200, f"Login failed: HTTP {status} {res}"
    token = res.get("accessToken")
    assert token, "No accessToken returned"
    print(f"Logged in successfully. Token length: {len(token)}, expiresIn: {res.get('expiresIn')}")

    # 5. Authenticated Student Profile
    status, res = http_request("GET", "/api/v1/students/me", token=token)
    print(f"[Step 5] GET /api/v1/students/me -> HTTP {status}")
    assert status == 200, f"Failed GET /api/v1/students/me: {res}"
    print(f"Profile: email={res.get('email')}, name={res.get('fullName')}, class={res.get('currentClass')}, board={res.get('board')}")

    # 6. Question Bank
    status, res = http_request("GET", "/api/v1/questions", token=token)
    print(f"[Step 6] GET /api/v1/questions -> HTTP {status}")
    assert status == 200, f"Failed GET /api/v1/questions: {res}"
    questions = res
    print(f"Total questions retrieved: {len(questions)}")
    assert len(questions) > 0, "No questions retrieved"

    # 7. Start Quiz Session
    status, res = http_request("POST", "/api/v1/quiz-sessions", token=token)
    print(f"[Step 7] POST /api/v1/quiz-sessions -> HTTP {status}")
    assert status in (200, 201), f"Failed to start quiz session: {res}"
    session_id = res.get("id")
    print(f"Started QuizSession ID: {session_id}, Status: {res.get('status')}")

    # 8. Submit Answers
    answers = []
    for q in questions:
        answers.append({
            "questionId": q["id"],
            "selectedOptionIndex": 0,
            "timeTakenMs": 2500
        })
    answer_payload = {"answers": answers}
    status, res = http_request("POST", f"/api/v1/quiz-sessions/{session_id}/answers", body=answer_payload, token=token)
    print(f"[Step 8] POST /api/v1/quiz-sessions/{session_id}/answers -> HTTP {status}")
    assert status == 200, f"Failed to save answers: {res}"
    print(f"Answers saved: count = {len(res) if isinstance(res, list) else res}")

    # 9. Submit Quiz Session
    status, res = http_request("POST", f"/api/v1/quiz-sessions/{session_id}/submit", token=token)
    print(f"[Step 9] POST /api/v1/quiz-sessions/{session_id}/submit -> HTTP {status}")
    assert status == 200, f"Failed to submit quiz session: {res}"
    print(f"Submitted session status: {res.get('status')}, answeredCount: {res.get('answeredQuestionsCount')}")

    # 10. V2 Recommendations
    status, res = http_request("GET", f"/api/v2/recommendations/{session_id}", token=token)
    print(f"[Step 10] GET /api/v2/recommendations/{session_id} -> HTTP {status}")
    assert status == 200, f"Failed GET /api/v2/recommendations/{session_id}: {res}"
    print(f"V2 Recommendation response: {res}")

    print("\n>>> ALL 10 SMOKE TEST STEPS PASSED SUCCESSFULLY! <<<")

if __name__ == "__main__":
    run()
