import requests
import uuid

BASE_URL = "http://localhost:8080/api/v1"

def print_res(name, res):
    print(f"[{name}] Status: {res.status_code}")
    print(f"[{name}] Body: {res.text[:200]}")
    print("-" * 40)

def main():
    print("=== SESSION BEHAVIOR VERIFICATION ===")
    
    # Scenario 1: No token
    res = requests.get(f"{BASE_URL}/dashboard")
    print_res("No Token", res)
    
    # Register and get valid token
    email = f"test_{uuid.uuid4().hex[:8]}@example.com"
    pwd = "Password123!"
    requests.post(f"{BASE_URL}/auth/register", json={
        "email": email, "password": pwd, "fullName": "Test User",
        "currentClass": "10", "board": "CBSE", "state": "MH"
    })
    res = requests.post(f"{BASE_URL}/auth/login", json={"email": email, "password": pwd})
    token = res.json()["accessToken"]
    headers = {"Authorization": f"Bearer {token}"}
    
    # Scenario 2: Valid Token
    res = requests.get(f"{BASE_URL}/dashboard", headers=headers)
    print_res("Valid Token", res)
    
    # Scenario 3: Malformed Token
    res = requests.get(f"{BASE_URL}/dashboard", headers={"Authorization": f"Bearer {token}xyz"})
    print_res("Malformed Token", res)
    
    # Delete user from DB directly using bash/psql or by just making an API call if it existed, but we don't have an endpoint for that.
    # We can use spring boot to run a small java code or just do it via H2 console or similar?
    # Actually, we can just send the token, and let's assume the DB was wiped. But we can't easily wipe DB from Python unless we hit an endpoint.
    pass
    
    # Scenario 5: Root URL
    res = requests.get("http://localhost:8080/")
    print_res("Root URL", res)
    
if __name__ == "__main__":
    main()
