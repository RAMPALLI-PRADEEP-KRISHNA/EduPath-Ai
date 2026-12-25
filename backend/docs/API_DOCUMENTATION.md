# EduPath AI — API Documentation

**Base URL:** `http://localhost:8080`  
**API Version:** v1  
**Content-Type:** `application/json`  
**Authentication:** Bearer JWT Token

---

## Table of Contents

1. [Authentication](#1-authentication)
   - [GET /api/v1/auth/test](#11-health-check)
   - [POST /api/v1/auth/register](#12-register)
   - [POST /api/v1/auth/login](#13-login)
2. [Student](#2-student)
   - [GET /api/v1/students/me](#21-get-current-student)
3. [Questions](#3-questions)
   - [GET /api/v1/questions](#31-get-active-questions)
4. [Quiz Sessions](#4-quiz-sessions)
   - [POST /api/v1/quiz-sessions](#41-start-quiz-session)
   - [GET /api/v1/quiz-sessions](#42-get-session-history)
   - [GET /api/v1/quiz-sessions/{id}](#43-get-session-by-id)
   - [POST /api/v1/quiz-sessions/{id}/submit](#44-submit-quiz-session)
5. [Answers](#5-answers)
   - [POST /api/v1/quiz-sessions/{sessionId}/answers](#51-save-answers)
6. [Recommendations](#6-recommendations)
   - [GET /api/v1/recommendations/{sessionId}](#61-get-recommendations-by-session)
7. [Dashboard](#7-dashboard)
   - [GET /api/v1/dashboard](#71-get-dashboard)
8. [Error Responses](#8-error-responses)

---

## Authentication Overview

Protected endpoints require a JWT token in the `Authorization` header:

```
Authorization: Bearer <access_token>
```

| Endpoint Pattern | Authentication |
|---|---|
| `/api/v1/auth/**` | ❌ Public |
| `/api/v1/questions/**` | ❌ Public |
| All other endpoints | ✅ JWT Required |

---

## 1. Authentication

### 1.1 Health Check

Check if the backend is running.

| Property | Value |
|---|---|
| **URL** | `/api/v1/auth/test` |
| **Method** | `GET` |
| **Authentication** | None |

#### Request

No request body.

#### Response

| Status | Description |
|---|---|
| `200 OK` | Server is running |

```
Backend Working Successfully
```

---

### 1.2 Register

Create a new student account and receive a JWT token.

| Property | Value |
|---|---|
| **URL** | `/api/v1/auth/register` |
| **Method** | `POST` |
| **Authentication** | None |

#### Request Body

```json
{
  "email": "student@example.com",
  "password": "SecurePass123",
  "fullName": "Rahul Sharma",
  "currentClass": 10,
  "board": "CBSE",
  "state": "Maharashtra"
}
```

#### Validation Rules

| Field | Type | Required | Rules |
|---|---|---|---|
| `email` | String | ✅ | Must be a valid email address |
| `password` | String | ✅ | 8–100 characters |
| `fullName` | String | ✅ | Max 150 characters |
| `currentClass` | Integer | ✅ | 8–12 |
| `board` | String | ✅ | Max 50 characters |
| `state` | String | ✅ | Max 100 characters |

#### Response

| Status | Description |
|---|---|
| `200 OK` | Registration successful |
| `400 Bad Request` | Validation failed |
| `500 Internal Server Error` | Email already exists |

#### Sample Response — `200 OK`

```json
{
  "accessToken": "eyJhbGciOiJIUzM4NCJ9.eyJzdWIiOiJzdHVkZW50QGV4YW1wbGUuY29tIiwiaWF0IjoxNzgzMzUxMTkxLCJleHAiOjE3ODMzNTIwOTF9.abc123...",
  "refreshToken": "",
  "tokenType": "Bearer",
  "expiresIn": 900000
}
```

#### Sample Response — `400 Bad Request` (Validation)

```json
{
  "timestamp": "2026-07-06T20:50:52.308",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/v1/auth/register",
  "details": [
    { "field": "email", "message": "Email must be valid" },
    { "field": "password", "message": "Password must be between 8 and 100 characters" },
    { "field": "state", "message": "State is required" }
  ]
}
```

#### Possible Errors

| Error | Cause |
|---|---|
| `Email already exists` | A student with this email is already registered |
| `Validation failed` | One or more fields fail validation constraints |

---

### 1.3 Login

Authenticate with email and password to receive a JWT token.

| Property | Value |
|---|---|
| **URL** | `/api/v1/auth/login` |
| **Method** | `POST` |
| **Authentication** | None |

#### Request Body

```json
{
  "email": "student@example.com",
  "password": "SecurePass123"
}
```

#### Validation Rules

| Field | Type | Required | Rules |
|---|---|---|---|
| `email` | String | ✅ | Must be a valid email address |
| `password` | String | ✅ | 8–100 characters |

#### Response

| Status | Description |
|---|---|
| `200 OK` | Login successful |
| `400 Bad Request` | Validation failed |
| `500 Internal Server Error` | Invalid credentials |

#### Sample Response — `200 OK`

```json
{
  "accessToken": "eyJhbGciOiJIUzM4NCJ9.eyJzdWIiOiJzdHVkZW50QGV4YW1wbGUuY29tIiwiaWF0IjoxNzgzMzUxMjUyLCJleHAiOjE3ODMzNTIxNTJ9.xyz789...",
  "refreshToken": "",
  "tokenType": "Bearer",
  "expiresIn": 900000
}
```

#### Possible Errors

| Error | Cause |
|---|---|
| `Invalid credentials` | Email not found or password doesn't match |
| `Validation failed` | Email or password fail validation constraints |

---

## 2. Student

### 2.1 Get Current Student

Retrieve the profile of the currently authenticated student.

| Property | Value |
|---|---|
| **URL** | `/api/v1/students/me` |
| **Method** | `GET` |
| **Authentication** | ✅ Bearer JWT |

#### Request

No request body. JWT token identifies the student.

#### Response

| Status | Description |
|---|---|
| `200 OK` | Student profile returned |
| `403 Forbidden` | Missing or invalid JWT token |
| `500 Internal Server Error` | Student not found in database |

#### Sample Response — `200 OK`

```json
{
  "id": 1,
  "email": "student@example.com",
  "fullName": "Rahul Sharma",
  "dateOfBirth": null,
  "gender": null,
  "currentClass": 10,
  "board": "CBSE",
  "state": "Maharashtra",
  "city": null,
  "schoolName": null,
  "interests": null,
  "enabled": true,
  "createdAt": "2026-07-06T20:50:52.133372",
  "updatedAt": "2026-07-06T20:50:52.133372"
}
```

#### Response Fields

| Field | Type | Nullable | Description |
|---|---|---|---|
| `id` | Long | No | Student ID |
| `email` | String | No | Email address |
| `fullName` | String | No | Full name |
| `dateOfBirth` | String (ISO date) | Yes | Date of birth (YYYY-MM-DD) |
| `gender` | String (enum) | Yes | `MALE`, `FEMALE`, `OTHER`, `PREFER_NOT_TO_SAY` |
| `currentClass` | Integer | No | Class/grade (8–12) |
| `board` | String | No | Education board (e.g., CBSE, ICSE) |
| `state` | String | No | Indian state |
| `city` | String | Yes | City |
| `schoolName` | String | Yes | School name |
| `interests` | String | Yes | Comma-separated interests |
| `enabled` | Boolean | No | Account active status |
| `createdAt` | String (ISO datetime) | No | Account creation time |
| `updatedAt` | String (ISO datetime) | No | Last update time |

> **Note:** Null fields are omitted from the response (Jackson `NON_NULL` inclusion).

---

## 3. Questions

### 3.1 Get Active Questions

Retrieve all active quiz questions ordered by `questionOrder`.

| Property | Value |
|---|---|
| **URL** | `/api/v1/questions` |
| **Method** | `GET` |
| **Authentication** | None (public) |

#### Request

No request body.

#### Response

| Status | Description |
|---|---|
| `200 OK` | List of active questions |

#### Sample Response — `200 OK`

```json
[
  {
    "id": 1,
    "questionText": "I like working with tools",
    "questionOrder": 1,
    "questionType": "SINGLE_CHOICE",
    "category": "INTEREST",
    "options": [
      { "optionIndex": 0, "optionText": "Strongly Disagree" },
      { "optionIndex": 1, "optionText": "Disagree" },
      { "optionIndex": 2, "optionText": "Neutral" },
      { "optionIndex": 3, "optionText": "Agree" },
      { "optionIndex": 4, "optionText": "Strongly Agree" }
    ]
  },
  {
    "id": 2,
    "questionText": "I enjoy solving problems",
    "questionOrder": 2,
    "questionType": "SINGLE_CHOICE",
    "category": "INTEREST",
    "options": [
      { "optionIndex": 0, "optionText": "Strongly Disagree" },
      { "optionIndex": 1, "optionText": "Agree" }
    ]
  }
]
```

#### Response Fields

| Field | Type | Description |
|---|---|---|
| `id` | Long | Question ID |
| `questionText` | String | The question text |
| `questionOrder` | Integer | Display order |
| `questionType` | String (enum) | `SINGLE_CHOICE` |
| `category` | String (enum) | `INTEREST`, `APTITUDE`, or `PERSONALITY` |
| `options` | Array | List of answer options |
| `options[].optionIndex` | Integer | Zero-based option index |
| `options[].optionText` | String | Display text for the option |

---

## 4. Quiz Sessions

### 4.1 Start Quiz Session

Create a new quiz session for the authenticated student.

| Property | Value |
|---|---|
| **URL** | `/api/v1/quiz-sessions` |
| **Method** | `POST` |
| **Authentication** | ✅ Bearer JWT |

#### Request

No request body.

#### Response

| Status | Description |
|---|---|
| `200 OK` | Session created |
| `403 Forbidden` | Missing or invalid JWT token |

#### Sample Response — `200 OK`

```json
{
  "id": 7,
  "studentId": 1,
  "status": "IN_PROGRESS",
  "startedAt": "2026-07-06T20:50:52.808849",
  "answeredCount": 0
}
```

---

### 4.2 Get Session History

Retrieve all quiz sessions for the authenticated student, ordered by most recent first.

| Property | Value |
|---|---|
| **URL** | `/api/v1/quiz-sessions` |
| **Method** | `GET` |
| **Authentication** | ✅ Bearer JWT |

#### Request

No request body.

#### Response

| Status | Description |
|---|---|
| `200 OK` | List of quiz sessions |
| `403 Forbidden` | Missing or invalid JWT token |

#### Sample Response — `200 OK`

```json
[
  {
    "id": 7,
    "studentId": 1,
    "status": "SUBMITTED",
    "startedAt": "2026-07-06T20:50:52.808849",
    "submittedAt": "2026-07-06T20:50:53.300390",
    "answeredCount": 2
  },
  {
    "id": 5,
    "studentId": 1,
    "status": "IN_PROGRESS",
    "startedAt": "2026-07-05T10:30:00.000000",
    "answeredCount": 0
  }
]
```

---

### 4.3 Get Session by ID

Retrieve a specific quiz session by its ID. Only returns sessions owned by the authenticated student.

| Property | Value |
|---|---|
| **URL** | `/api/v1/quiz-sessions/{id}` |
| **Method** | `GET` |
| **Authentication** | ✅ Bearer JWT |

#### Path Parameters

| Parameter | Type | Description |
|---|---|---|
| `id` | Long | Quiz session ID |

#### Response

| Status | Description |
|---|---|
| `200 OK` | Session details returned |
| `403 Forbidden` | Missing or invalid JWT token |
| `500 Internal Server Error` | Session not found or not owned by student |

#### Sample Response — `200 OK`

```json
{
  "id": 7,
  "studentId": 1,
  "status": "IN_PROGRESS",
  "startedAt": "2026-07-06T20:50:52.808849",
  "answeredCount": 2
}
```

#### QuizSessionResponse Fields

| Field | Type | Nullable | Description |
|---|---|---|---|
| `id` | Long | No | Session ID |
| `studentId` | Long | No | Owning student ID |
| `status` | String (enum) | No | `IN_PROGRESS`, `SUBMITTED`, or `SCORED` |
| `startedAt` | String (ISO datetime) | No | Session start time |
| `submittedAt` | String (ISO datetime) | Yes | Submission time (null if not submitted) |
| `scoredAt` | String (ISO datetime) | Yes | Scoring time (null if not scored) |
| `scoreR` | Number | Yes | RIASEC Realistic score |
| `scoreI` | Number | Yes | RIASEC Investigative score |
| `scoreA` | Number | Yes | RIASEC Artistic score |
| `scoreS` | Number | Yes | RIASEC Social score |
| `scoreE` | Number | Yes | RIASEC Enterprising score |
| `scoreC` | Number | Yes | RIASEC Conventional score |
| `primaryCode` | String (enum) | Yes | Primary RIASEC code: `R`,`I`,`A`,`S`,`E`,`C` |
| `secondaryCode` | String (enum) | Yes | Secondary RIASEC code |
| `answeredCount` | Long | No | Number of answers submitted |

> **Note:** Score fields and RIASEC codes are null until the session is scored. Null fields are omitted from the response.

---

### 4.4 Submit Quiz Session

Submit a quiz session, changing its status from `IN_PROGRESS` to `SUBMITTED`.

| Property | Value |
|---|---|
| **URL** | `/api/v1/quiz-sessions/{id}/submit` |
| **Method** | `POST` |
| **Authentication** | ✅ Bearer JWT |

#### Path Parameters

| Parameter | Type | Description |
|---|---|---|
| `id` | Long | Quiz session ID |

#### Request

No request body.

#### Response

| Status | Description |
|---|---|
| `200 OK` | Session submitted |
| `403 Forbidden` | Missing or invalid JWT token |
| `500 Internal Server Error` | Session not found or not owned by student |

#### Sample Response — `200 OK`

```json
{
  "id": 7,
  "studentId": 1,
  "status": "SUBMITTED",
  "startedAt": "2026-07-06T20:50:52.808849",
  "submittedAt": "2026-07-06T20:50:53.300390",
  "answeredCount": 2
}
```

#### Possible Errors

| Error | Cause |
|---|---|
| `Quiz session not found` | Session ID doesn't exist or doesn't belong to the student |

---

## 5. Answers

### 5.1 Save Answers

Save one or more answers for a quiz session. Supports upsert — re-submitting an answer for the same question updates the existing answer.

| Property | Value |
|---|---|
| **URL** | `/api/v1/quiz-sessions/{sessionId}/answers` |
| **Method** | `POST` |
| **Authentication** | ✅ Bearer JWT |

#### Path Parameters

| Parameter | Type | Description |
|---|---|---|
| `sessionId` | Long | Quiz session ID |

#### Request Body

```json
{
  "answers": [
    {
      "questionId": 1,
      "selectedOptionIndex": 3
    },
    {
      "questionId": 2,
      "selectedOptionIndex": 4
    }
  ]
}
```

#### Validation Rules

| Field | Type | Required | Rules |
|---|---|---|---|
| `answers` | Array | ✅ | Must contain at least one answer |
| `answers[].questionId` | Long | ✅ | Must reference an existing question |
| `answers[].selectedOptionIndex` | Integer | ✅ | Must be ≥ 0 |

#### Response

| Status | Description |
|---|---|
| `200 OK` | Answers saved |
| `400 Bad Request` | Validation failed (empty answers list, missing fields) |
| `403 Forbidden` | Missing or invalid JWT token |
| `500 Internal Server Error` | Session not found, session not active, or question not found |

#### Sample Response — `200 OK`

```json
[
  {
    "id": 7,
    "quizSessionId": 7,
    "questionId": 1,
    "selectedOptionIndex": 3,
    "answeredAt": "2026-07-06T20:50:53.143788"
  },
  {
    "id": 8,
    "quizSessionId": 7,
    "questionId": 2,
    "selectedOptionIndex": 4,
    "answeredAt": "2026-07-06T20:50:53.196803"
  }
]
```

#### Response Fields

| Field | Type | Description |
|---|---|---|
| `id` | Long | Answer ID |
| `quizSessionId` | Long | Parent session ID |
| `questionId` | Long | Answered question ID |
| `selectedOptionIndex` | Integer | Index of the selected option |
| `answeredAt` | String (ISO datetime) | Time the answer was saved |

#### Possible Errors

| Error | Cause |
|---|---|
| `Quiz session not found` | Session ID doesn't exist or doesn't belong to the student |
| `Answers can only be saved for active sessions` | Session status is not `IN_PROGRESS` |
| `Question not found: {id}` | Referenced question ID doesn't exist |
| `At least one answer is required` | Empty answers array |

---

## 6. Recommendations

### 6.1 Get Recommendations by Session

Retrieve all recommendations generated for a specific quiz session, ordered by rank.

| Property | Value |
|---|---|
| **URL** | `/api/v1/recommendations/{sessionId}` |
| **Method** | `GET` |
| **Authentication** | ✅ Bearer JWT |

#### Path Parameters

| Parameter | Type | Description |
|---|---|---|
| `sessionId` | Long | Quiz session ID |

#### Response

| Status | Description |
|---|---|
| `200 OK` | List of recommendations (may be empty) |
| `403 Forbidden` | Missing or invalid JWT token |
| `500 Internal Server Error` | Session not found or not owned by student |

#### Sample Response — `200 OK`

```json
[
  {
    "id": 1,
    "studentId": 1,
    "quizSessionId": 7,
    "recommendationType": "STREAM",
    "title": "Science (PCM)",
    "code": "SCIENCE_PCM",
    "rankOrder": 1,
    "matchScore": 92.50,
    "rationale": "Based on your strong Investigative and Realistic scores, Science with Physics, Chemistry, and Mathematics is recommended.",
    "createdAt": "2026-07-06T21:00:00.000000"
  },
  {
    "id": 2,
    "studentId": 1,
    "quizSessionId": 7,
    "recommendationType": "CAREER",
    "title": "Software Engineer",
    "code": "SOFTWARE_ENGINEER",
    "rankOrder": 2,
    "matchScore": 88.75,
    "rationale": "Your problem-solving aptitude and investigative interests align well with software engineering.",
    "createdAt": "2026-07-06T21:00:00.000000"
  }
]
```

#### Response Fields

| Field | Type | Description |
|---|---|---|
| `id` | Long | Recommendation ID |
| `studentId` | Long | Student ID |
| `quizSessionId` | Long | Source quiz session ID |
| `recommendationType` | String (enum) | `STREAM` or `CAREER` |
| `title` | String | Recommendation title |
| `code` | String | Unique code identifier |
| `rankOrder` | Integer | Rank (1 = best match) |
| `matchScore` | Number | Match percentage (0.00–100.00) |
| `rationale` | String | Explanation for the recommendation |
| `createdAt` | String (ISO datetime) | When the recommendation was generated |

#### Possible Errors

| Error | Cause |
|---|---|
| `Student not found` | Authenticated user not found in database |
| `Quiz session not found` | Session ID doesn't exist or doesn't belong to the student |

---

## 7. Dashboard

### 7.1 Get Dashboard

Retrieve a composite dashboard view containing the student profile, latest quiz session, and all recommendations.

| Property | Value |
|---|---|
| **URL** | `/api/v1/dashboard` |
| **Method** | `GET` |
| **Authentication** | ✅ Bearer JWT |

#### Request

No request body.

#### Response

| Status | Description |
|---|---|
| `200 OK` | Dashboard data returned |
| `403 Forbidden` | Missing or invalid JWT token |
| `500 Internal Server Error` | Student not found |

#### Sample Response — `200 OK`

```json
{
  "student": {
    "id": 1,
    "email": "student@example.com",
    "fullName": "Rahul Sharma",
    "currentClass": 10,
    "board": "CBSE",
    "state": "Maharashtra",
    "enabled": true,
    "createdAt": "2026-07-06T20:50:52.133372",
    "updatedAt": "2026-07-06T20:50:52.133372"
  },
  "latestQuizSession": {
    "id": 7,
    "studentId": 1,
    "status": "SUBMITTED",
    "startedAt": "2026-07-06T20:50:52.808849",
    "submittedAt": "2026-07-06T20:50:53.300390",
    "answeredCount": 2
  },
  "topRecommendations": [
    {
      "id": 1,
      "studentId": 1,
      "quizSessionId": 7,
      "recommendationType": "STREAM",
      "title": "Science (PCM)",
      "code": "SCIENCE_PCM",
      "rankOrder": 1,
      "matchScore": 92.50,
      "rationale": "Strong Investigative and Realistic alignment.",
      "createdAt": "2026-07-06T21:00:00.000000"
    }
  ]
}
```

#### Response Fields

| Field | Type | Nullable | Description |
|---|---|---|---|
| `student` | Object | No | Student profile (see [StudentResponse](#21-get-current-student)) |
| `latestQuizSession` | Object | Yes | Most recent quiz session (see [QuizSessionResponse](#43-get-session-by-id)), null if no sessions |
| `topRecommendations` | Array | No | All recommendations (may be empty list) |

---

## 8. Error Responses

### Standard Error Format

All errors follow this structure:

```json
{
  "timestamp": "2026-07-06T15:20:52.249+00:00",
  "status": 500,
  "error": "Internal Server Error",
  "path": "/api/v1/auth/register"
}
```

### Validation Error Format

Validation failures include field-level details:

```json
{
  "timestamp": "2026-07-06T20:50:52.308",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/v1/auth/register",
  "details": [
    { "field": "email", "message": "Email must be valid" },
    { "field": "password", "message": "Password must be between 8 and 100 characters" }
  ]
}
```

### HTTP Status Code Reference

| Status Code | Meaning | When |
|---|---|---|
| `200 OK` | Success | Request processed successfully |
| `400 Bad Request` | Validation error | Request body fails validation constraints |
| `403 Forbidden` | Authentication required | Missing, invalid, or expired JWT token |
| `500 Internal Server Error` | Server error | Business logic error (not found, duplicate, invalid state) |

### Common Error Messages

| Message | Endpoint(s) | Cause |
|---|---|---|
| `Email already exists` | POST /auth/register | Duplicate email registration |
| `Invalid credentials` | POST /auth/login | Wrong email or password |
| `Student not found` | All authenticated endpoints | JWT user not in database |
| `Quiz session not found` | Quiz, Answer, Recommendation endpoints | Invalid session ID or ownership mismatch |
| `Answers can only be saved for active sessions` | POST /answers | Session not in `IN_PROGRESS` status |
| `Question not found: {id}` | POST /answers | Invalid question ID in answer |

---

## Enums Reference

### Gender

```
MALE | FEMALE | OTHER | PREFER_NOT_TO_SAY
```

### QuestionType

```
SINGLE_CHOICE
```

### QuestionCategory

```
INTEREST | APTITUDE | PERSONALITY
```

### QuizSessionStatus

```
IN_PROGRESS | SUBMITTED | SCORED
```

### RecommendationType

```
STREAM | CAREER
```

### RiasecCode

```
R (Realistic) | I (Investigative) | A (Artistic) | S (Social) | E (Enterprising) | C (Conventional)
```

---

## Configuration

### JWT Token

| Property | Value |
|---|---|
| Algorithm | HS384 |
| Token Type | Bearer |
| Access Token Expiry | 900,000 ms (15 minutes) |
| Refresh Token Expiry | 604,800,000 ms (7 days) |

### CORS

| Property | Value |
|---|---|
| Allowed Origins | `http://localhost:5173`, `http://localhost:3000` |
| Allowed Methods | GET, POST, PUT, PATCH, DELETE, OPTIONS |
| Credentials | Allowed |

### Server

| Property | Value |
|---|---|
| Port | 8080 |
| Context Path | `/` |
| JSON Null Handling | Null fields omitted from responses |
| Date Format | ISO 8601 (not timestamps) |
