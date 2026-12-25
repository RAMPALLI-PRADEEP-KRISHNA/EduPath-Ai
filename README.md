# EduPath AI

> **AI-Assisted Academic & Career Guidance Platform for University Students**

---

## 1. Project Overview

EduPath AI is a full-stack academic and career-fit assessment platform built with **Spring Boot 3**, **MySQL 8**, and **React 19**. It evaluates students across a 63-question multi-domain assessment, computes deterministic domain scores and a persisted `FeatureSnapshot`, and generates explainable `CourseFit` recommendations backed by governed, versioned `CourseProfile` definitions.

See [docs/SYSTEM_DIAGRAMS.md](docs/SYSTEM_DIAGRAMS.md) for the complete architecture, ER, workflow, and scoring diagrams.

---

## 2. Problem Statement

Students choosing undergraduate degrees or academic tracks often rely on generic advice or opaque heuristics that fail to explain *why* a course fits or where evidence is incomplete. Conversely, academic institutions need a transparent, auditable, and version-controlled governance workflow before publishing course-fit models to students.

---

## 3. Objectives

- Deliver a 63-question multi-domain assessment (Interest, Aptitude, Personality/RIASEC, Study Style, Situational Judgment, Mental Readiness, and External Influence).
- Persist an immutable per-session `FeatureSnapshot` with explicit `assessmentVersion` (`UNIVERSITY_V2`) and `scoringVersion` (`2.0`).
- Compute deterministic, explainable `CourseFit` rankings (`TOP_N = 5`) from governed `ACTIVE` `CourseProfile`s.
- Enforce evidence-based `CourseProfile` governance (`DRAFT` -> `REVIEW` -> `ACTIVE` -> `ARCHIVED`) with role-based access control (`ADMIN` / `STUDENT`).
- Separate V1 legacy assessment/recommendation stability from V2 post-commit recommendation persistence.

---

## 4. Features

### Student Features
- **Authentication & Profile**: JWT-based registration, login, and student profile management (`/api/v1/auth/**`, `/api/v1/students/me`).
- **Assessment Flow**: 63-question assessment with auto-save, session resume, jumpable question navigator, and response-time tracking.
- **Dashboard & Reports**: Student Command Center with RIASEC summary, V2 top course-fit cards, compatibility breakdown charts, Student DNA Report (`/results`), and Detailed V2 Explanations (`/v2-results`).
- **Feedback**: Post-assessment recommendation feedback submission (`/api/v1/feedback/submit/{sessionId}`).

### Admin Features
- **CourseProfile Governance**: Create `DRAFT` profiles, edit domain weights, submit for `REVIEW`, record evidence-backed `APPROVED`/`REJECTED` decisions, unlock rejected profiles to `DRAFT`, activate `APPROVED` profiles (`ACTIVE`), create new versions, and `ARCHIVED` prior versions (`/api/admin/course-profiles/**`).
- **Rule & Audit Inspection**: Admin rule analysis and audit endpoints (`/api/admin/rules/**`).

---

## 5. Technology Stack

| Layer | Technologies |
| :--- | :--- |
| **Backend** | Java 21 (compiled with release 17), Spring Boot 3.2.5, Spring Security, JJWT 0.12.5, Spring Data JPA / Hibernate 6, Flyway 9.22.3, Spring Boot Actuator, Maven 3.9.9 |
| **Database** | MySQL 8.0 (`edupath_ai`) |
| **Frontend** | React 19, Vite 8, Tailwind CSS 4, React Router 7, Axios, Recharts 3, Lucide React, Oxlint |

---

## 6. Architecture

EduPath AI follows a layered, event-decoupled architecture:
- **Presentation Layer**: React 19 SPA (`frontend/`) communicating over REST with Axios + JWT Bearer interceptors.
- **API & Security Layer**: Spring Boot controllers with stateless `JwtAuthenticationFilter`, BCrypt password hashing, and `@RequestMapping` RBAC (`/api/admin/**` restricted to `ROLE_ADMIN`).
- **Domain & Engine Layer**:
  - `ScoringEngineServiceImpl` orchestrates `DimensionScorer` implementations to produce a `FeatureSnapshot`.
  - `QuizSubmittedEventListener` (`@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)`) triggers `V2RecommendationService` (`Propagation.REQUIRES_NEW`) after quiz submission commits.
  - `V2RecommendationOrchestrator`, `CourseFitCalculator`, `CourseRecommendationRanker`, `CourseRecommendationExplanationService`, and `V2RecommendationPersistenceService` compute and persist V2 recommendations.
- **Persistence Layer**: Spring Data JPA repositories + Flyway SQL migrations (`V1`–`V15`).

---

## 7. System Workflow

1. **Student Journey**: Register -> Login -> Update Profile -> Start `QuizSession` (`IN_PROGRESS`) -> Answer 63 questions (auto-saved & resumable) -> Submit (`SCORED`, locked with `PESSIMISTIC_WRITE`) -> `FeatureSnapshot` persisted -> `QuizSubmittedEvent` (`AFTER_COMMIT`) -> V2 `CourseFit` calculation & persistence -> View Dashboard / V2 Explanations.
2. **Admin Governance Journey**: Login (`ADMIN`) -> Create `DRAFT` -> Edit weights -> Submit (`REVIEW`, validated by `CourseProfileValidator`) -> Record `APPROVED` or `REJECTED` review with evidence -> (If `REJECTED`: unlock to `DRAFT`) -> Activate (`ACTIVE`, at most one per course) -> Create new version / Archive (`ARCHIVED`).

---

## 8. Database Design

Managed by Flyway (`V1__init_schema.sql` through `V15__repair_v2_personality_and_mr_question_options.sql`):

| Table | Purpose |
| :--- | :--- |
| `students` | User accounts, BCrypt password hashes, academic metadata, and `role` (`STUDENT` / `ADMIN`). |
| `questions` | Assessment question bank (`active`, `category`, `question_order`, `options_json`). |
| `quiz_sessions` | Student assessment attempts (`IN_PROGRESS`, `SUBMITTED`, `SCORED`) and V1 summary scores. |
| `answers` | Per-question student selections, `response_time_ms`, and `is_correct` (for aptitude). |
| `feature_snapshots` | Versioned V2 domain score JSON payloads (`UNIVERSITY_V2` / `2.0`) linked 1:1 to `quiz_sessions`. |
| `courses` | Target academic courses/programs (`name`, `description`, `category`). |
| `course_profiles` | Versioned course weight profiles (`status`, `version`, `source`, 5 weight JSON columns, `provenance_metadata_json`). |
| `course_career_pathways` | Career pathway strings associated with a `course`. |
| `recommendations` | Legacy V1 rule-based recommendations. |
| `v2_recommendations` | Persisted historical V2 recommendations (`quiz_session_id`, `course_id`, `course_profile_id`, `rank_order`, compatibility scores, explanation JSONs). |

---

## 9. Assessment Methodology

The active University V2 assessment consists of **63 questions** across **7 domains**:
1. **Interest** (12 dimensions)
2. **Aptitude** (5 cognitive dimensions: Numerical, Logical, Pattern, Analytical, Verbal — timed & scored for correctness)
3. **Personality / RIASEC** (12 `UNI-PER-*` questions mapping to `R, I, A, S, E, C`)
4. **Study Style** (5 bipolar study pairs)
5. **Situational Judgment (SJT)** (4 decision-making dimensions)
6. **Mental Readiness** (diagnostic context only)
7. **External Influence** (diagnostic context only)

---

## 10. Scoring Methodology

- `ScoringEngineServiceImpl` loads all session `Answer`s and invokes each `DimensionScorer`.
- **Personality / RIASEC (`PersonalityScorer`)**:
  - Uses **question-level opportunity counting** (each answered personality question contributes at most 1 opportunity per RIASEC domain, regardless of how many options reference that domain).
  - Endorsement counts increment only for the option selected by the student.
  - Assigns a **4-tier RIASEC measurement status**:
    - `SUFFICIENT_EVIDENCE`
    - `LOW_EVIDENCE`
    - `MEASURED_ZERO_PREFERENCE` (dimension appeared in answered opportunities, selected 0 times; scored `0.00` without implying lack of ability)
    - `UNMEASURED` (never represented in answered opportunities)

---

## 11. CourseProfile Methodology

- `CourseProfile`s model target degree/course expectations across the 5 scored domains (`EXPERT_BASELINE`, `CURRICULUM_DERIVED`, or `EMPIRICALLY_CALIBRATED`) using a **0–4 relevance scale** normalized into domain weights.
- **Lifecycle**: `DRAFT` -> `REVIEW` (validated by `CourseProfileValidator` on submit) -> `APPROVED` (explicit review decision with evidence references & justification while in `REVIEW`) -> `ACTIVE` (at most one `ACTIVE` profile per `course_id` via `uq_active_course`) -> `ARCHIVED`.
- Currently, the 5 pilot `CourseProfile`s (`id=1..5`) are seeded in `REVIEW` status (`0` `ACTIVE`).

---

## 12. CourseFit Formula

The frozen `CourseFitCalculator` formula is:

$$\text{CourseFit} = 0.30 \cdot \text{Interest} + 0.25 \cdot \text{Aptitude} + 0.20 \cdot \text{RIASEC} + 0.15 \cdot \text{Study} + 0.10 \cdot \text{Situational}$$

- **Study Pair Formula**: $\text{PairCompatibility} = 100 - | \text{Student} - \text{Course} |$ across the 5 canonical study pairs (`Structured/Flexible`, `Theory/Application`, `Independent/Collaborative`, `Deep Exploration/Efficient Completion`, `Planned/Adaptive Response`).
- **Exclusions**: `Mental Readiness` and `External Influence` are strictly excluded from `CourseFit` calculation and ranking.
- **Ranking (`CourseRecommendationRanker`)**: `TOP_N = 5`, sorted deterministically by:
  1. `courseFit` DESC
  2. `interestCompatibility` DESC
  3. `aptitudeCompatibility` DESC
  4. `courseId` ASC
  - Sets `closeScoreTie = true` when adjacent scores differ by $\le 1.0$.

---

## 13. API Documentation

| Group | Base Path | Key Endpoints |
| :--- | :--- | :--- |
| **Auth** | `/api/v1/auth` | `POST /register`, `POST /login`, `GET /test` (`permitAll`) |
| **Student** | `/api/v1/students` | `GET /me`, `PUT /me` |
| **Questions** | `/api/v1/questions` | `GET /` (`permitAll`) |
| **Quiz Sessions & Answers** | `/api/v1/quiz-sessions` | `POST /`, `GET /`, `GET /{id}`, `POST /{id}/submit`, `GET /{id}/next-question`, `POST /{sessionId}/answers`, `GET /{sessionId}/answers` |
| **Dashboard & Feedback** | `/api/v1/dashboard`, `/api/v1/feedback` | `GET /api/v1/dashboard`, `POST /api/v1/feedback/submit/{sessionId}` |
| **Recommendations** | `/api/v1/recommendations`, `/api/v2/recommendations` | `GET /api/v1/recommendations/{sessionId}`, `GET /api/v2/recommendations/{sessionId}` |
| **Admin CourseProfiles** | `/api/admin/course-profiles` | `GET /`, `GET /courses`, `GET /active`, `GET /review`, `GET /{id}`, `GET /course/{courseId}/history`, `POST /`, `PUT /{id}`, `POST /{id}/submit`, `POST /{id}/review`, `POST /{id}/unlock-correction`, `POST /{id}/activate`, `POST /{id}/archive`, `POST /{id}/new-version` |
| **Admin Rules** | `/api/admin/rules` | `GET /analysis`, `GET /optimizer-suggestions`, `GET /audit-logs/{sessionId}`, `POST /approve/{analysisId}` |
| **Health** | `/actuator/health` | `GET /actuator/health` (`permitAll`, `show-details: never` in `prod`) |

---

## 14. Authentication & Security

- **Stateless JWT**: Signed with HMAC-SHA (`JWT_SECRET`, minimum 256-bit) via `JwtService` and validated per request by `JwtAuthenticationFilter`.
- **Passwords**: Hashed with `BCryptPasswordEncoder` in `AuthServiceImpl`.
- **RBAC**: `/api/admin/**` requires `ROLE_ADMIN`; unauthenticated requests return `401`; unauthorized role access returns `403`.
- **Student Ownership**: Session, answer, feedback, and recommendation endpoints enforce ownership via `findByIdAndStudent(sessionId, student)` (`404` on mismatch).
- **Error Sanitization**: `GlobalExceptionHandler` returns sanitized HTTP `500` messages without leaking SQL or stack details.

---

## 15. Installation Instructions

### Prerequisites
- **Java 21** (JDK 21)
- **Apache Maven 3.9.9+**
- **MySQL 8.0**
- **Node.js 20+ & npm**

---

## 16. Environment Variables

Copy the provided templates (never commit real `.env` files):
- Backend: [`backend/.env.example`](backend/.env.example) (`SPRING_PROFILES_ACTIVE`, `PORT`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `JWT_EXPIRATION_MS`, `JWT_REFRESH_EXPIRATION_MS`, `CORS_ALLOWED_ORIGINS`)
- Frontend: [`frontend/.env.example`](frontend/.env.example) (`VITE_API_BASE_URL` — must include `/api/v1`)

---

## 17. Database Setup

1. Ensure MySQL 8.0 is running on `127.0.0.1:3306`.
2. Create an empty database `edupath_ai` (or allow Flyway/JDBC `createDatabaseIfNotExist=true` in `dev`).
3. On startup, Flyway automatically validates and applies `V1` through `V15` (`spring.jpa.hibernate.ddl-auto: validate`).

---

## 18. Backend Execution

From `backend/`:
- **Development (`dev` profile)**:
  ```cmd
  mvn spring-boot:run -Dspring-boot.run.profiles=dev
  ```
- **Production (`prod` profile)**:
  ```cmd
  java -jar target/edupath-ai-1.0.0-SNAPSHOT.jar --spring.profiles.active=prod
  ```

---

## 19. Frontend Execution

From `frontend/`:
```cmd
npm install
npm run dev
npm run lint
npm run build
```

---

## 20. Testing Instructions

From `backend/`:
```cmd
mvn test
```
Runs **197 automated tests** across 26 test classes covering:
- Scoring engine & `MappingParser` / `PersonalityScorer` unit tests
- `CourseFitCalculator`, `CourseRecommendationRanker`, and `CourseRecommendationExplanationService`
- V2 persistence & `QuizSubmittedEventListener` (`AFTER_COMMIT` + `REQUIRES_NEW`)
- Admin `CourseProfile` lifecycle, validation, and RBAC (`401`/`403`/`404`/`409`)
- `SystemIntegrationWorkflowTest` (10-step Admin governance + negative security/concurrency scenarios)

---

## 21. Deployment Instructions

See [`phase2f63_implementation_deliverables/PHASE_2F63_DEPLOYMENT_PREP_REPORT.md`](phase2f63_implementation_deliverables/PHASE_2F63_DEPLOYMENT_PREP_REPORT.md) for the complete deployment plan, hosting options, cost estimates, and pre/post-deployment verification checklists.
- Build backend JAR: `mvn clean package` -> `backend/target/edupath-ai-1.0.0-SNAPSHOT.jar`
- Build frontend static bundle: `npm run build` -> `frontend/dist/`

---

## 22. Known Limitations

1. **Malformed `options_json` in Non-Personality `V9` Questions (Phase 2F-51 Defect #1)**: `UNI-INT-*`, `UNI-STY-*`, and `UNI-SJT-*` rows in `V9` contain malformed JSON strings, leaving `interest_profile_json`, `study_profile_json`, and `situational_profile_json` empty (`{}`) in `FeatureSnapshot`. Once any `CourseProfile` is activated, `CourseFitCalculator.validateStudentCompleteness` will reject `{}` snapshots until an approved `V16` repair migration fixes those `V9` rows.
2. **Legacy V1 Audit Log Serialization (Phase 2F-51 Defect #2)**: `RuleBasedRecommendationEngine` logs an audit-save serialization error at `RuleBasedRecommendationEngine.java:108` during V1 generation (non-fatal to quiz submission).
3. **Zero `ACTIVE` Pilot `CourseProfile`s**: All 5 pilot `CourseProfile`s (`id=1..5`) remain in `REVIEW` awaiting human SME review (`APPROVED`) and explicit Admin activation. Until activated, `GET /api/v2/recommendations/{sessionId}` legitimately returns `recommendations: []`.
4. **In-Memory `QuizSubmittedEvent`**: Post-commit V2 generation runs via Spring's in-memory `AFTER_COMMIT` event; a JVM crash between quiz commit and V2 persistence would leave a `SCORED` session with no persisted V2 rows until retried/backfilled.
5. **Nested Frontend Directory**: The active React app resides at `frontend/` inside the repository root.

---

## 23. Future Enhancements

- Approved `V16` data-repair migration for `V9` `UNI-INT-*`, `UNI-STY-*`, and `UNI-SJT-*` `options_json` + secondary indexes on `course_profiles(course_id, status)`.
- Human SME review and controlled activation of the 5 pilot `CourseProfile`s.
- Scheduled or admin-triggered V2 recommendation backfill for any `SCORED` sessions missing `v2_recommendations`.
- Cloud deployment to managed MySQL + Spring Boot host + static CDN.
