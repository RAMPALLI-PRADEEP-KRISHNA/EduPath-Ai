import requests

BASE_URL = "http://localhost:8080/api/v1"

import uuid
def main():
    email = f"dash_test_{uuid.uuid4()}@example.com"
    pwd = "Password123!"
    
    # Register
    print("Registering...")
    res = requests.post(f"{BASE_URL}/auth/register", json={
        "email": email,
        "password": pwd,
        "fullName": "Dash Test",
        "currentClass": "10",
        "board": "CBSE",
        "state": "MH"
    })
    print(res.status_code, res.text)
    
    # Login
    print("Logging in...")
    res = requests.post(f"{BASE_URL}/auth/login", json={
        "email": email,
        "password": pwd
    })
    print(res.status_code, res.text)
    token = res.json()["accessToken"]
    headers = {"Authorization": f"Bearer {token}"}
    
    print("\n--- Dashboard Initial ---")
    res = requests.get(f"{BASE_URL}/dashboard", headers=headers)
    print(res.status_code, res.text)
    
    print("\n--- Start Assessment 1 ---")
    res = requests.post(f"{BASE_URL}/quiz-sessions", headers=headers)
    print(res.status_code, res.text)
    
    print("\n--- Dashboard After Session 1 ---")
    res = requests.get(f"{BASE_URL}/dashboard", headers=headers)
    print(res.status_code, res.text)
    
    print("\n--- Start Assessment 2 ---")
    res = requests.post(f"{BASE_URL}/quiz-sessions", headers=headers)
    print(res.status_code, res.text)
    
    print("\n--- Dashboard After Session 2 ---")
    res = requests.get(f"{BASE_URL}/dashboard", headers=headers)
    print(res.status_code, res.text)
    
if __name__ == "__main__":
    main()
