# EduPath AI — Project Architecture Document

> **Project Title:** EduPath AI — Intelligent Career Guidance Platform for Students  
> **Technology Stack:** Spring Boot 3.2 · Java 17 · MySQL 8.0 · JWT · Flyway  
> **Architecture Pattern:** Layered (MVC) with RESTful API  
> **Prepared For:** B.Tech Final Year Project

---

## Table of Contents

1. [High-Level Architecture](#1-high-level-architecture)
2. [Folder Structure](#2-folder-structure)
3. [Database Design](#3-database-design)
4. [Authentication Flow](#4-authentication-flow)
5. [Quiz Flow](#5-quiz-flow)
6. [Adaptive Quiz Workflow](#6-adaptive-quiz-workflow)
7. [Recommendation Flow](#7-recommendation-flow)
8. [Dashboard Flow](#8-dashboard-flow)
9. [API Layer](#9-api-layer)
10. [Service Layer](#10-service-layer)
11. [Repository Layer](#11-repository-layer)
12. [Entity Relationships](#12-entity-relationships)
13. [Technology Justification](#13-technology-justification)
14. [Future Scope](#14-future-scope)

---

## 1. High-Level Architecture

EduPath AI follows a **layered architecture** where each layer has a single responsibility and communicates only with its adjacent layers. This ensures separation of concerns, testability, and maintainability.

```
┌─────────────────────────────────────────────────────┐
│                    CLIENT LAYER                      │
│          (React / Mobile App / Postman)              │
└──────────────────────┬──────────────────────────────┘
                       │ HTTP (JSON)
                       ▼
┌─────────────────────────────────────────────────────┐
│               SECURITY LAYER (Filter)                │
│   ┌─────────────────────────────────────────────┐   │
│   │         JwtAuthenticationFilter              │   │
│   │   • Extracts JWT from Authorization header   │   │
│   │   • Validates token signature & expiry       │   │
│   │   • Sets SecurityContext                     │   │
│   └─────────────────────────────────────────────┘   │
│   ┌─────────────────────────────────────────────┐   │
│   │         SecurityConfig (Filter Chain)        │   │
│   │   • Public: /auth/**, /questions/**          │   │
│   │   • Protected: All other endpoints           │   │
│   │   • Stateless session management             │   │
│   │   • CORS configured for frontend origins     │   │
│   └─────────────────────────────────────────────┘   │
└──────────────────────┬──────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────┐
│                CONTROLLER LAYER (API)                │
│                                                      │
│   AuthController        QuizSessionController        │
│   StudentController     AnswerController             │
│   QuestionController    RecommendationController     │
│   DashboardController                                │
│                                                      │
│   • Request validation (@Valid)                       │
│   • Route mapping (@RequestMapping)                  │
│   • Delegates to Service layer                       │
└──────────────────────┬──────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────┐
│                 SERVICE LAYER (Business)              │
│                                                      │
│   AuthServiceImpl          QuizSessionServiceImpl    │
│   StudentServiceImpl       AnswerServiceImpl         │
│   QuestionServiceImpl      RecommendationServiceImpl │
│   DashboardServiceImpl                               │
│                                                      │
│   • Business logic & validation                      │
│   • Transaction management (@Transactional)          │
│   • DTO ↔ Entity conversion (EntityMapper)           │
│   • Security context access (SecurityUtils)          │
│   • SLF4J logging                                    │
└──────────────────────┬──────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────┐
│              REPOSITORY LAYER (Data Access)          │
│                                                      │
│   StudentRepository        AnswerRepository          │
│   QuestionRepository       RecommendationRepository  │
│   QuizSessionRepository                              │
│                                                      │
│   • Spring Data JPA interfaces                       │
│   • Derived query methods                            │
│   • Inherits CRUD from JpaRepository                 │
└──────────────────────┬──────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────┐
│                 DATABASE LAYER                        │
│              MySQL 8.0 (edupath_ai)                  │
│                                                      │
│   students · questions · quiz_sessions               │
│   answers · recommendations                          │
│                                                      │
│   • Schema managed by Flyway migrations              │
│   • Hibernate validates entity ↔ schema mapping      │
│   • DATETIME(6) microsecond precision                │
└─────────────────────────────────────────────────────┘
```

### Key Architectural Decisions

| Decision | Rationale |
|---|---|
| **Stateless JWT** | No server-side sessions → horizontally scalable |
| **Interface-based services** | Loose coupling; easy to swap implementations |
| **Constructor injection** | Immutability; compile-time safety (via Lombok `@RequiredArgsConstructor`) |
| **DTO pattern** | Decouples API contracts from database entities |
| **Flyway migrations** | Version-controlled, repeatable schema changes |
| **`ddl-auto: validate`** | Hibernate verifies entity mappings but never modifies schema |

---

## 2. Folder Structure

```
src/main/java/com/edupath/ai/
│
├── EduPathAiApplication.java          # Spring Boot entry point
│
├── config/                            # Configuration & cross-cutting concerns
│   ├── CorsConfig.java                #   CORS policy (allowed origins, methods)
│   ├── GlobalExceptionHandler.java    #   Centralized error handling (@RestControllerAdvice)
│   ├── JwtProperties.java             #   JWT config binding (secret, expiry)
│   └── SecurityConfig.java            #   Spring Security filter chain
│
├── controller/                        # REST API endpoints
│   ├── AuthController.java            #   POST /auth/register, /auth/login
│   ├── StudentController.java         #   GET /students/me
│   ├── QuestionController.java        #   GET /questions
│   ├── QuizSessionController.java     #   POST, GET /quiz-sessions
│   ├── AnswerController.java          #   POST /quiz-sessions/{id}/answers
│   ├── RecommendationController.java  #   GET /recommendations/{sessionId}
│   └── DashboardController.java       #   GET /dashboard
│
├── dto/                               # Data Transfer Objects
│   ├── auth/
│   │   ├── RegisterRequest.java       #   Registration input with validation
│   │   ├── LoginRequest.java          #   Login input with validation
│   │   └── AuthResponse.java          #   JWT token response
│   ├── student/
│   │   ├── StudentResponse.java       #   Student profile output
│   │   └── StudentProfileRequest.java #   Profile update input
│   ├── question/
│   │   ├── QuestionResponse.java      #   Question with parsed options
│   │   └── QuestionOptionDto.java     #   Single option (index + text)
│   ├── quiz/
│   │   └── QuizSessionResponse.java   #   Session status, scores, counts
│   ├── answer/
│   │   ├── AnswerRequest.java         #   Single answer (questionId + optionIndex)
│   │   ├── SaveAnswersRequest.java    #   Batch answer wrapper
│   │   └── AnswerResponse.java        #   Saved answer confirmation
│   ├── recommendation/
│   │   └── RecommendationResponse.java#   Career/stream recommendation
│   ├── dashboard/
│   │   └── DashboardResponse.java     #   Composite dashboard view
│   ├── common/
│   │   └── ErrorResponse.java         #   Structured error with field details
│   └── mapper/
│       └── EntityMapper.java          #   Centralized entity ↔ DTO conversion
│
├── entity/                            # JPA Entities (database models)
│   ├── Student.java                   #   User account
│   ├── Question.java                  #   Quiz question with JSON options
│   ├── QuizSession.java               #   Quiz attempt lifecycle
│   ├── QuizSessionStatus.java         #   Enum: IN_PROGRESS, SUBMITTED, SCORED
│   ├── Answer.java                    #   Student's response to a question
│   ├── Recommendation.java            #   AI-generated career suggestion
│   ├── RecommendationType.java        #   Enum: STREAM, CAREER
│   ├── RiasecCode.java                #   Enum: R, I, A, S, E, C
│   ├── QuestionType.java              #   Enum: SINGLE_CHOICE
│   └── QuestionCategory.java          #   Enum: INTEREST, APTITUDE, PERSONALITY
│
├── repository/                        # Spring Data JPA Repositories
│   ├── StudentRepository.java
│   ├── QuestionRepository.java
│   ├── QuizSessionRepository.java
│   ├── AnswerRepository.java
│   └── RecommendationRepository.java
│
├── security/                          # JWT & security utilities
│   ├── JwtService.java                #   Token generation & validation (HS384)
│   ├── JwtAuthenticationFilter.java   #   Servlet filter for JWT processing
│   └── SecurityUtils.java             #   Extract current user from SecurityContext
│
├── service/                           # Service interfaces
│   ├── AuthService.java
│   ├── StudentService.java
│   ├── QuestionService.java
│   ├── QuizSessionService.java
│   ├── AnswerService.java
│   ├── RecommendationService.java
│   ├── DashboardService.java
│   └── impl/                          # Service implementations
│       ├── AuthServiceImpl.java
│       ├── StudentServiceImpl.java
│       ├── QuestionServiceImpl.java
│       ├── QuizSessionServiceImpl.java
│       ├── AnswerServiceImpl.java
│       ├── RecommendationServiceImpl.java
│       └── DashboardServiceImpl.java
│
└── exception/                         # (Reserved for custom exceptions)

src/main/resources/
├── application.yml                    # Main config (Flyway, JPA, JWT, CORS)
├── application-dev.yml                # Dev profile (MySQL local connection)
└── db/
    ├── migration/
    │   └── V1__init_schema.sql        # Flyway: initial database schema
    └── seed/
        ├── README.md                  # Seed usage guide
        ├── seed_all.sql               # Master seed runner
        └── R__seed_questions.sql      # Question seed data
```

---

## 3. Database Design

### Entity-Relationship Diagram

```
┌──────────────┐       1:N        ┌──────────────────┐
│   students   │─────────────────▶│  quiz_sessions   │
│              │                  │                  │
│ PK id        │                  │ PK id            │
│    email (UK)│                  │ FK student_id    │
│    full_name │                  │    status (ENUM) │
│    password  │                  │    started_at    │
│    class     │                  │    submitted_at  │
│    board     │                  │    scored_at     │
│    state     │                  │    score_r..c    │
│    enabled   │                  │    primary_code  │
│    created_at│                  │    secondary_code│
└──────────────┘                  └────────┬─────────┘
       │                                   │
       │ 1:N                          1:N  │  1:N
       │                                   │
       ▼                                   ▼
┌──────────────────┐              ┌──────────────┐
│ recommendations  │              │   answers    │
│                  │              │              │
│ PK id            │              │ PK id        │
│ FK student_id    │              │ FK session_id│
│ FK session_id    │              │ FK question_id│
│    type (ENUM)   │              │    option_idx│
│    title         │              │    answered_at│
│    code          │              │              │
│    rank_order    │              │ UK (session,  │
│    match_score   │              │     question) │
│    rationale     │              └──────┬───────┘
└──────────────────┘                     │
                                         │ N:1
                                         ▼
                                  ┌──────────────┐
                                  │  questions   │
                                  │              │
                                  │ PK id        │
                                  │    text      │
                                  │    order     │
                                  │    type(ENUM)│
                                  │    category  │
                                  │    options   │
                                  │    (JSON)    │
                                  │    active    │
                                  └──────────────┘
```

### Table Details

#### `students`
| Column | Type | Constraints | Description |
|---|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT | Primary key |
| email | VARCHAR(255) | UNIQUE, NOT NULL | Login identifier |
| password_hash | VARCHAR(255) | NOT NULL | BCrypt encoded |
| full_name | VARCHAR(150) | NOT NULL | Display name |
| current_class | INT | NOT NULL | Grade 8–12 |
| board | VARCHAR(50) | NOT NULL | CBSE, ICSE, etc. |
| state | VARCHAR(100) | NOT NULL | Indian state |
| enabled | TINYINT(1) | DEFAULT 1 | Account active flag |

#### `questions`
| Column | Type | Description |
|---|---|---|
| id | BIGINT | Primary key |
| question_text | TEXT | The question itself |
| question_order | INT | Display sequence |
| question_type | ENUM('SINGLE_CHOICE') | Answer format |
| category | ENUM('INTEREST','APTITUDE','PERSONALITY') | RIASEC dimension |
| options_json | TEXT | JSON array of `{optionIndex, optionText}` |
| active | TINYINT(1) | Whether question is in active quiz |

#### `quiz_sessions`
| Column | Type | Description |
|---|---|---|
| id | BIGINT | Primary key |
| student_id | BIGINT | FK → students |
| status | ENUM('IN_PROGRESS','SUBMITTED','SCORED') | Session lifecycle |
| score_r through score_c | DECIMAL(5,2) | RIASEC dimension scores |
| primary_code / secondary_code | ENUM('R','I','A','S','E','C') | Top two codes |

#### `answers`
| Column | Type | Description |
|---|---|---|
| id | BIGINT | Primary key |
| quiz_session_id | BIGINT | FK → quiz_sessions |
| question_id | BIGINT | FK → questions |
| selected_option_index | INT | Chosen option (0-indexed) |
| UK | (quiz_session_id, question_id) | Ensures one answer per question per session |

#### `recommendations`
| Column | Type | Description |
|---|---|---|
| id | BIGINT | Primary key |
| student_id | BIGINT | FK → students |
| quiz_session_id | BIGINT | FK → quiz_sessions |
| recommendation_type | ENUM('STREAM','CAREER') | Stream or career path |
| title | VARCHAR(200) | e.g., "Science (PCM)" |
| match_score | DECIMAL(5,2) | Percentage match (0–100) |
| rank_order | INT | Recommendation priority |
| rationale | TEXT | Explanation for the recommendation |

---

## 4. Authentication Flow

EduPath AI uses **stateless JWT authentication** with HS384 signing.

```
┌──────────┐                          ┌──────────────┐                    ┌────────┐
│  Client  │                          │ AuthController│                    │   DB   │
└────┬─────┘                          └──────┬───────┘                    └───┬────┘
     │                                       │                                │
     │  POST /auth/register                  │                                │
     │  {email, password, name, class...}    │                                │
     │──────────────────────────────────────▶│                                │
     │                                       │  existsByEmail(email)?         │
     │                                       │───────────────────────────────▶│
     │                                       │◀───────────────────────────────│
     │                                       │                                │
     │                                       │  IF exists → 500 error         │
     │                                       │                                │
     │                                       │  BCrypt.encode(password)       │
     │                                       │  save(Student)                 │
     │                                       │───────────────────────────────▶│
     │                                       │◀───────────────────────────────│
     │                                       │                                │
     │                                       │  JwtService.generateToken()    │
     │                                       │                                │
     │  {accessToken, tokenType, expiresIn}  │                                │
     │◀──────────────────────────────────────│                                │
     │                                       │                                │
     │                                       │                                │
     │  GET /students/me                     │                                │
     │  Authorization: Bearer <token>        │                                │
     │──────────────────────────────────────▶│                                │
     │                                       │                                │
     │           ┌─────────────────────────┐ │                                │
     │           │ JwtAuthenticationFilter │ │                                │
     │           │ 1. Extract token        │ │                                │
     │           │ 2. Validate signature   │ │                                │
     │           │ 3. Check expiry         │ │                                │
     │           │ 4. Set SecurityContext  │ │                                │
     │           └─────────────────────────┘ │                                │
     │                                       │                                │
     │  {id, email, fullName, ...}           │                                │
     │◀──────────────────────────────────────│                                │
```

### JWT Token Structure

```
Header:    { "alg": "HS384" }
Payload:   { "sub": "student@email.com", "iat": 1783351191, "exp": 1783352091 }
Signature: HMACSHA384(header + "." + payload, SECRET_KEY)
```

| Property | Value |
|---|---|
| Algorithm | HS384 (HMAC-SHA384) |
| Subject | Student email |
| Access Token TTL | 15 minutes (900,000 ms) |
| Refresh Token TTL | 7 days (604,800,000 ms) |

### Security Filter Chain

```
Request → DisableEncodeUrl → WebAsyncManager → SecurityContextHolder
        → HeaderWriter → CORS → Logout → JwtAuthenticationFilter
        → RequestCache → SecurityContextAware → Anonymous
        → SessionManagement → ExceptionTranslation → Authorization
```

---

## 5. Quiz Flow

The quiz follows a **stateful session lifecycle** with three stages.

```
┌─────────────────────────────────────────────────────────────┐
│                    QUIZ SESSION LIFECYCLE                     │
│                                                              │
│  ┌──────────────┐    save      ┌──────────────┐   score    ┌──────────┐
│  │ IN_PROGRESS  │───answers───▶│  SUBMITTED   │──────────▶│  SCORED  │
│  │              │              │              │            │          │
│  │ • Created    │              │ • Locked     │            │ • RIASEC │
│  │ • Accepting  │              │ • No more    │            │   scores │
│  │   answers    │              │   answers    │            │ • Codes  │
│  └──────────────┘              └──────────────┘            └──────────┘
│        ▲                              ▲
│        │ POST /quiz-sessions          │ POST /quiz-sessions/{id}/submit
│        │                              │
└────────┴──────────────────────────────┴──────────────────────┘
```

### Step-by-Step Flow

```
1. Student starts quiz
   POST /api/v1/quiz-sessions
   → Creates QuizSession (status = IN_PROGRESS)
   → Returns session ID

2. Frontend fetches questions
   GET /api/v1/questions
   → Returns all active questions with options
   → Questions ordered by question_order ASC

3. Student answers questions (one or more at a time)
   POST /api/v1/quiz-sessions/{id}/answers
   Body: { answers: [{ questionId: 1, selectedOptionIndex: 3 }] }
   → Upserts answers (saves new or updates existing)
   → Only allowed when session is IN_PROGRESS
   → Returns saved answer confirmations

4. Student submits quiz
   POST /api/v1/quiz-sessions/{id}/submit
   → Changes status: IN_PROGRESS → SUBMITTED
   → Sets submittedAt timestamp
   → No more answers allowed after this

5. (Future) Scoring engine processes session
   → Calculates RIASEC scores from answers
   → Sets primaryCode, secondaryCode
   → Changes status: SUBMITTED → SCORED
```

### Answer Upsert Logic

```
For each answer in request:
  1. Find existing Answer by (session, questionId)
  2. If exists → update selectedOptionIndex
  3. If not exists → create new Answer
  4. Set answeredAt = now()
  5. Save within @Transactional boundary
```

---

## 6. Adaptive Quiz Workflow

This section describes the complete Version 1 adaptive workflow for students taking the career guidance quiz. The current architecture fully supports the first half of this flow (session creation and answer recording), while the dynamic adaptation and recommendation generation are planned for immediate future development.

**Workflow Steps:**

1. **Student Login** (Implemented)
   - Student authenticates and receives JWT token.
2. **Student Profile** (Implemented)
   - Dashboard retrieves student profile and history.
3. **Start Quiz** (Implemented)
   - POST to create a new quiz session (`IN_PROGRESS`).
4. **Create Quiz Session** (Implemented)
   - Database creates session and returns session ID.
5. **Load First Question** (Implemented)
   - Fetches the first question based on `question_order`.
6. **Student Answers** (Implemented)
   - Student selects an option.
7. **Save Answer** (Implemented)
   - Backend records the `selectedOptionIndex` for that question in the session.
8. **Adaptive Rule Engine** (Future Implementation)
   - Instead of static ordering, an engine evaluates the current answers to determine the optimal next question.
9. **Select Next Question** (Future Implementation)
   - System returns the dynamically chosen next question to the frontend.
10. **Repeat Until Completion** (Implemented)
    - Process continues until all required questions are answered.
11. **Submit Quiz** (Implemented)
    - Session status is updated to `SUBMITTED`.
12. **Calculate RIASEC Profile** (Future Implementation)
    - Backend tallies scores across the RIASEC dimensions and assigns primary/secondary codes.
13. **Generate Recommendations** (Future Implementation)
    - System maps the RIASEC profile to specific career and stream recommendations.
14. **Dashboard** (Implemented)
    - Student views aggregated data including their latest recommendations (currently from pre-seeded data).
15. **Download PDF Report** (Future Implementation)
    - Student downloads a comprehensive PDF of their results.

---

## 7. Recommendation Flow

Recommendations connect quiz results to actionable career guidance.

**Current Implementation:**
The backend currently retrieves pre-generated recommendations associated with a student or quiz session directly from the database (e.g., loaded via database seeds).

**Future Implementation:**
The system will automatically calculate the RIASEC score upon quiz submission and generate dynamic recommendations based on those scores.

```
┌─────────────┐     ┌──────────────┐     ┌──────────────────┐
│ Quiz Session │────▶│ RIASEC Score │────▶│ Recommendations  │
│ (Future)     │     │ Calculation  │     │ (Generated)      │
│              │     │              │     │ • STREAM type    │
│ Answers with │     │ R: 85.50     │     │   (Science PCM)  │
│ option       │     │ I: 92.00     │     │                  │
│ selections   │     │ A: 45.25     │     │ • CAREER type    │
│              │     │ S: 60.75     │     │   (Engineer)     │
│              │     │ E: 30.00     │     │                  │
│              │     │ C: 55.50     │     │ Ranked by        │
│              │     │              │     │ match_score      │
│              │     │ Primary: I   │     │                  │
│              │     │ Secondary: R │     │ With rationale   │
└─────────────┘     └──────────────┘     └──────────────────┘
```

### RIASEC Model

EduPath AI is based on **Holland's RIASEC theory** — a widely accepted career assessment framework:

| Code | Type | Description | Example Careers |
|---|---|---|---|
| **R** | Realistic | Hands-on, practical, physical tasks | Engineer, Mechanic, Architect |
| **I** | Investigative | Analytical, intellectual, scientific | Scientist, Doctor, Researcher |
| **A** | Artistic | Creative, expressive, unstructured | Designer, Writer, Musician |
| **S** | Social | Helping, teaching, interpersonal | Teacher, Counselor, Nurse |
| **E** | Enterprising | Leading, persuading, managing | Manager, Lawyer, Entrepreneur |
| **C** | Conventional | Organizing, data-driven, systematic | Accountant, Analyst, Administrator |

### Recommendation Data Model

```
Recommendation {
    type:        STREAM | CAREER
    title:       "Science (PCM)"
    code:        "SCIENCE_PCM"
    rankOrder:   1 (highest match)
    matchScore:  92.50%
    rationale:   "Your strong Investigative score suggests..."
}
```

---

## 8. Dashboard Flow

The dashboard aggregates data from multiple services into a single API call.

```
GET /api/v1/dashboard
        │
        ▼
┌───────────────────────────────────────────┐
│          DashboardServiceImpl             │
│                                           │
│  1. getCurrentStudent()                   │
│     └─▶ StudentRepository.findByEmail()   │
│         └─▶ EntityMapper.toStudentResponse│
│                                           │
│  2. getLatestQuizSession()                │
│     └─▶ QuizSessionRepository             │
│         .findByStudentOrderByStartedAtDesc│
│         └─▶ sessions.get(0) [first]       │
│         └─▶ AnswerRepository.count()      │
│         └─▶ EntityMapper.toQuizResponse   │
│                                           │
│  3. getRecommendations()                  │
│     └─▶ RecommendationRepository          │
│         .findByStudentOrderByCreatedAtDesc│
│         └─▶ EntityMapper.toRecommList     │
│                                           │
│  4. Build DashboardResponse               │
│     {                                     │
│       student: StudentResponse,           │
│       latestQuizSession: QuizSession?,    │
│       topRecommendations: [Reco...]       │
│     }                                     │
└───────────────────────────────────────────┘
```

---

## 9. API Layer

### Endpoint Map

| Module | Method | Endpoint | Auth | Description |
|---|---|---|---|---|
| **Auth** | GET | `/api/v1/auth/test` | ❌ | Health check |
| | POST | `/api/v1/auth/register` | ❌ | Create account + JWT |
| | POST | `/api/v1/auth/login` | ❌ | Authenticate + JWT |
| **Student** | GET | `/api/v1/students/me` | ✅ | Current user profile |
| **Questions** | GET | `/api/v1/questions` | ❌ | Active questions list |
| **Quiz** | POST | `/api/v1/quiz-sessions` | ✅ | Start new session |
| | GET | `/api/v1/quiz-sessions` | ✅ | Session history |
| | GET | `/api/v1/quiz-sessions/{id}` | ✅ | Get session details |
| | POST | `/api/v1/quiz-sessions/{id}/submit` | ✅ | Submit session |
| **Answers** | POST | `/api/v1/quiz-sessions/{sid}/answers` | ✅ | Save answers (batch) |
| **Recommendations** | GET | `/api/v1/recommendations/{sid}` | ✅ | Get session recommendations |
| **Dashboard** | GET | `/api/v1/dashboard` | ✅ | Composite dashboard |

### Controller Design Principles

- **Thin controllers** — Controllers contain zero business logic; they only delegate to services
- **`@Valid`** on all `@RequestBody` parameters for automatic Bean Validation
- **`@RequiredArgsConstructor`** for constructor injection via Lombok
- **Consistent base paths** — All under `/api/v1/` for versioning

### Error Handling

```
GlobalExceptionHandler (@RestControllerAdvice)
├── MethodArgumentNotValidException → 400 Bad Request
│   └── Includes field-level error details
└── RuntimeException → 500 Internal Server Error
    └── Includes error message in response body
```

---

## 10. Service Layer

### Service Interface → Implementation Mapping

| Interface | Implementation | Responsibilities |
|---|---|---|
| `AuthService` | `AuthServiceImpl` | Register, login, JWT generation |
| `StudentService` | `StudentServiceImpl` | Profile retrieval |
| `QuestionService` | `QuestionServiceImpl` | Active question listing |
| `QuizSessionService` | `QuizSessionServiceImpl` | Session lifecycle (start, get, submit) |
| `AnswerService` | `AnswerServiceImpl` | Answer upsert with validation |
| `RecommendationService` | `RecommendationServiceImpl` | Recommendation retrieval |
| `DashboardService` | `DashboardServiceImpl` | Aggregated dashboard data |

### Cross-Cutting Patterns

**Transaction Management:**
- Write operations: `@Transactional` (e.g., `register`, `startSession`, `saveAnswers`, `submitSession`)
- Read operations: `@Transactional(readOnly = true)` — enables Hibernate read-only optimizations

**Security Context Access:**
```
SecurityUtils.getCurrentUsername()
  → SecurityContextHolder.getContext().getAuthentication().getName()
  → Returns email from JWT subject claim
```

**DTO Conversion:**
```
EntityMapper (Utility Class)
  ├── toStudentResponse(Student) → StudentResponse
  ├── toQuestionResponse(Question) → QuestionResponse
  ├── toQuizSessionResponse(QuizSession, Long) → QuizSessionResponse
  ├── toAnswerResponse(Answer) → AnswerResponse
  ├── toRecommendationResponse(Recommendation) → RecommendationResponse
  ├── toQuestionResponseList(List) → List<QuestionResponse>
  └── toRecommendationResponseList(List) → List<RecommendationResponse>
```

---

## 11. Repository Layer

### Repository Methods

| Repository | Method | Type | Used By |
|---|---|---|---|
| **StudentRepository** | `findByEmail(String)` | Derived Query | Auth, Student, Quiz, Answer, Recommendation, Dashboard |
| | `existsByEmail(String)` | Derived Query | Auth (duplicate check) |
| **QuestionRepository** | `findByActiveTrueOrderByQuestionOrderAsc()` | Derived Query | Question |
| **QuizSessionRepository** | `findByStudentOrderByStartedAtDesc(Student)` | Derived Query | Quiz, Dashboard |
| | `findByIdAndStudent(Long, Student)` | Derived Query | Quiz, Answer, Recommendation |
| **AnswerRepository** | `findByQuizSessionAndQuestionId(QuizSession, Long)` | Derived Query | Answer (upsert) |
| | `countByQuizSession(QuizSession)` | Derived Query | Quiz, Dashboard |
| **RecommendationRepository** | `findByQuizSessionOrderByRankOrderAsc(QuizSession)` | Derived Query | Recommendation |
| | `findByStudentOrderByCreatedAtDesc(Student)` | Derived Query | Dashboard |

All repositories extend `JpaRepository<Entity, Long>`, inheriting standard CRUD methods (`save`, `findById`, `findAll`, `delete`, etc.).

---

## 12. Entity Relationships

### Relationship Summary

| Relationship | Type | FK Location | Cascade |
|---|---|---|---|
| Student → QuizSession | One-to-Many | `quiz_sessions.student_id` | None |
| Student → Recommendation | One-to-Many | `recommendations.student_id` | None |
| QuizSession → Answer | One-to-Many | `answers.quiz_session_id` | None |
| QuizSession → Recommendation | One-to-Many | `recommendations.quiz_session_id` | None |
| Question → Answer | One-to-Many | `answers.question_id` | None |

### Entity Annotations Overview

| Entity | Key Annotations |
|---|---|
| `Student` | `@Entity`, `@Table(name = "students")`, `@Builder`, `@Getter`, `@Setter` |
| `Question` | `@Entity`, `@Table(name = "questions")`, `@Enumerated(EnumType.STRING)` |
| `QuizSession` | `@Entity`, `@ManyToOne` → Student, `@OneToMany` → Answer/Recommendation |
| `Answer` | `@Entity`, `@ManyToOne` → QuizSession + Question, Unique constraint on (session, question) |
| `Recommendation` | `@Entity`, `@ManyToOne` → Student + QuizSession |

### Lifecycle Timestamps

All entities use `@PrePersist` and `@PreUpdate` callbacks to automatically set `createdAt` and `updatedAt` fields with microsecond precision (`DATETIME(6)`).

---

## 13. Technology Justification

| Technology | Version | Why Chosen |
|---|---|---|
| **Java** | 17 (LTS) | Industry standard, strong typing, mature ecosystem |
| **Spring Boot** | 3.2.5 | Auto-configuration, embedded server, production-ready |
| **Spring Security** | 6.2 | Comprehensive authentication/authorization framework |
| **Spring Data JPA** | 3.2 | Eliminates boilerplate data access code |
| **Hibernate** | 6.4 | ORM with compile-time entity validation |
| **MySQL** | 8.0 | Widely supported RDBMS with JSON support |
| **Flyway** | 9.22 | Database migration versioning and CI/CD compatibility |
| **Lombok** | 1.18 | Reduces Java boilerplate (getters, constructors, builders) |
| **JWT (jjwt)** | 0.12.5 | Stateless authentication for scalable REST APIs |
| **Maven** | 3.9.12 | Dependency management and build automation |

---

## 14. Future Scope

### Short-Term Enhancements

| Feature | Description | Complexity |
|---|---|---|
| **RIASEC Scoring Engine** | Automatic score calculation from quiz answers | Medium |
| **Rule-Based Recommendation Engine** | Algorithmic career matching using RIASEC profiles (No AI/ML in V1) | Medium |
| **Adaptive Rule Engine** | Dynamically select the next quiz question based on previous answers | Medium |
| **Profile Update API** | Allow students to update profile details | Low |

### Medium-Term Features

| Feature | Description |
|---|---|
| **Question Bank Expansion** | Support for APTITUDE and PERSONALITY categories with full Likert scales |
| **Refresh Token Rotation** | Secure token refresh without re-login | Medium |
| **Password Reset Flow** | Email-based password recovery | Medium |
| **PDF Report Generation** | Downloadable comprehensive PDF of quiz results and recommendations |

### Long-Term Vision

| Feature | Description |
|---|---|
| **Admin Dashboard & RBAC** | Student analytics, recommendation oversight, and multi-role access (Admin, Counselor) |
| **Multi-Language Support** | Questions and recommendations in regional languages |
| **Mobile Application** | React Native or Flutter client consuming the existing REST API |
| **Analytics & Reporting** | Student performance trends, cohort analysis, school-level dashboards |
| **External API Integration** | Career information from government databases, university admission data |

---

> **Document Version:** 1.0  
> **Last Updated:** July 2026  
> **Architecture Pattern:** Layered MVC with RESTful API  
> **Total Source Files:** 62 Java files  
> **Total API Endpoints:** 12  
> **Database Tables:** 5
