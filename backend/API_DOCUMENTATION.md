# EduPath AI API Documentation

This document provides a comprehensive overview of the EduPath AI backend API endpoints.

---

## Base URL
`http://localhost:8080`

## Common Responses

### Authentication Error
**Code:** `403 Forbidden`  
**Description:** Returned when a valid JWT token is not provided in the `Authorization` header for protected endpoints.
```json
{
  "timestamp": "2026-07-05T12:00:00",
  "status": 403,
  "error": "Forbidden",
  "path": "/api/v1/..."
}
```

### Validation Error
**Code:** `400 Bad Request`  
**Description:** Returned when request body validation fails (e.g., missing fields, invalid email).
```json
{
  "timestamp": "2026-07-05T12:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/v1/...",
  "details": [
    {
      "field": "email",
      "message": "Email is required"
    }
  ]
}
```

---

## 1. Authentication Module

### 1.1 Register Student
Registers a new student and returns JWT tokens.

- **Endpoint:** `/api/v1/auth/register`
- **Method:** `POST`
- **Authentication Required:** No
- **HTTP Status Codes:** `200 OK`, `400 Bad Request` (Validation Failed), `500 Internal Server Error` (Email already exists)

**Request Body (`application/json`)**
```json
{
  "email": "student@example.com",
  "password": "Password123!",
  "fullName": "John Doe",
  "currentClass": 10,
  "board": "CBSE",
  "state": "Karnataka",
  "city": "Bengaluru",
  "schoolName": "Delhi Public School",
  "interests": "Coding, Reading"
}
```

**Response Body**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR...",
  "refreshToken": "",
  "tokenType": "Bearer",
  "expiresIn": 86400000
}
```

### 1.2 Login Student
Authenticates a student and returns JWT tokens.

- **Endpoint:** `/api/v1/auth/login`
- **Method:** `POST`
- **Authentication Required:** No
- **HTTP Status Codes:** `200 OK`, `400 Bad Request`, `500 Internal Server Error` (Invalid credentials)

**Request Body (`application/json`)**
```json
{
  "email": "student@example.com",
  "password": "Password123!"
}
```

**Response Body**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR...",
  "refreshToken": "",
  "tokenType": "Bearer",
  "expiresIn": 86400000
}
```

---

## 2. Student Module

### 2.1 Get Current Student Profile
Retrieves the profile of the currently authenticated student.

- **Endpoint:** `/api/v1/students/me`
- **Method:** `GET`
- **Authentication Required:** Yes (`Bearer <token>`)
- **HTTP Status Codes:** `200 OK`, `403 Forbidden`

**Response Body**
```json
{
  "id": 1,
  "email": "student@example.com",
  "fullName": "John Doe",
  "dateOfBirth": null,
  "gender": null,
  "currentClass": 10,
  "board": "CBSE",
  "state": "Karnataka",
  "city": "Bengaluru",
  "schoolName": "Delhi Public School",
  "interests": "Coding, Reading",
  "enabled": true,
  "createdAt": "2026-07-05T12:00:00",
  "updatedAt": "2026-07-05T12:00:00"
}
```

---

## 3. Questions Module

### 3.1 Get Active Questions
Retrieves the list of active assessment questions.

- **Endpoint:** `/api/v1/questions`
- **Method:** `GET`
- **Authentication Required:** Yes (`Bearer <token>`) / Public (based on config)
- **HTTP Status Codes:** `200 OK`

**Response Body**
```json
[
  {
    "id": 1,
    "questionText": "I like to build things with my hands.",
    "questionOrder": 1,
    "questionType": "SINGLE_CHOICE",
    "category": "PERSONALITY",
    "options": [
      {
        "optionIndex": 0,
        "optionText": "Strongly Disagree"
      },
      {
        "optionIndex": 4,
        "optionText": "Strongly Agree"
      }
    ]
  }
]
```

---

## 4. Quiz Session Module

### 4.1 Start Quiz Session
Starts a new assessment session for the student.

- **Endpoint:** `/api/v1/quiz-sessions`
- **Method:** `POST`
- **Authentication Required:** Yes (`Bearer <token>`)
- **HTTP Status Codes:** `200 OK`, `403 Forbidden`

**Response Body**
```json
{
  "id": 101,
  "studentId": 1,
  "status": "IN_PROGRESS",
  "startedAt": "2026-07-05T12:00:00",
  "submittedAt": null,
  "scoredAt": null,
  "scoreR": null,
  "primaryCode": null,
  "secondaryCode": null,
  "answeredCount": 0
}
```

### 4.2 Get Session History
Retrieves all quiz sessions for the logged-in student, ordered by most recent first.

- **Endpoint:** `/api/v1/quiz-sessions`
- **Method:** `GET`
- **Authentication Required:** Yes (`Bearer <token>`)
- **HTTP Status Codes:** `200 OK`, `403 Forbidden`

**Response Body**
```json
[
  {
    "id": 101,
    "status": "IN_PROGRESS",
    "startedAt": "2026-07-05T12:00:00",
    "answeredCount": 5
  }
]
```

### 4.3 Get Specific Session
Retrieves details of a specific quiz session.

- **Endpoint:** `/api/v1/quiz-sessions/{id}`
- **Method:** `GET`
- **Authentication Required:** Yes (`Bearer <token>`)
- **HTTP Status Codes:** `200 OK`, `403 Forbidden`, `500 Internal Server Error` (Session not found)

**Response Body**
```json
{
  "id": 101,
  "status": "IN_PROGRESS",
  "startedAt": "2026-07-05T12:00:00",
  "answeredCount": 5
}
```

### 4.4 Save Answers
Saves one or more answers for an in-progress session.

- **Endpoint:** `/api/v1/quiz-sessions/{sessionId}/answers`
- **Method:** `POST`
- **Authentication Required:** Yes (`Bearer <token>`)
- **HTTP Status Codes:** `200 OK`, `400 Bad Request`, `403 Forbidden`, `500 Internal Server Error`

**Request Body (`application/json`)**
```json
{
  "answers": [
    {
      "questionId": 1,
      "selectedOptionIndex": 3
    },
    {
      "questionId": 2,
      "selectedOptionIndex": 1
    }
  ]
}
```

**Response Body**
```json
[
  {
    "id": 501,
    "quizSessionId": 101,
    "questionId": 1,
    "selectedOptionIndex": 3,
    "answeredAt": "2026-07-05T12:05:00"
  }
]
```

### 4.5 Submit Session
Marks the session as submitted.

- **Endpoint:** `/api/v1/quiz-sessions/{id}/submit`
- **Method:** `POST`
- **Authentication Required:** Yes (`Bearer <token>`)
- **HTTP Status Codes:** `200 OK`, `403 Forbidden`

**Response Body**
```json
{
  "id": 101,
  "status": "SUBMITTED",
  "startedAt": "2026-07-05T12:00:00",
  "submittedAt": "2026-07-05T12:15:00",
  "answeredCount": 25
}
```

---

## 5. Recommendation Module

### 5.1 Get Recommendations by Session
Retrieves the calculated recommendations (careers/streams) for a completed quiz session.

- **Endpoint:** `/api/v1/recommendations/{sessionId}`
- **Method:** `GET`
- **Authentication Required:** Yes (`Bearer <token>`)
- **HTTP Status Codes:** `200 OK`, `403 Forbidden`

**Response Body**
```json
[
  {
    "id": 1001,
    "quizSessionId": 101,
    "recommendationType": "CAREER",
    "title": "Software Engineer",
    "code": "IR",
    "matchScore": 95.5,
    "rationale": "High logical reasoning and technical aptitude.",
    "rankOrder": 1
  }
]
```

---

## 6. Dashboard Module

### 6.1 Get User Dashboard
Aggregates the logged-in student's profile, their most recent quiz session, and top recommendations into a single summary view.

- **Endpoint:** `/api/v1/dashboard`
- **Method:** `GET`
- **Authentication Required:** Yes (`Bearer <token>`)
- **HTTP Status Codes:** `200 OK`, `403 Forbidden`

**Response Body**
```json
{
  "student": {
    "id": 1,
    "email": "student@example.com",
    "fullName": "John Doe",
    "currentClass": 10
  },
  "latestQuizSession": {
    "id": 101,
    "status": "SUBMITTED",
    "answeredCount": 25
  },
  "topRecommendations": [
    {
      "title": "Software Engineer",
      "matchScore": 95.5,
      "rankOrder": 1
    }
  ]
}
```
