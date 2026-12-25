# Phase 2F-60: Performance and Reliability Report

## 1. Status Table

| Task | Status | Evidence |
| :--- | :--- | :--- |
| **N+1 Query & Fetch Strategy Audit** | FIXED & VERIFIED | Eliminated N+1 queries in `QuizSessionServiceImpl.getSessionHistory()` (batch count query) and `V2RecommendationRepository.findByQuizSessionIdOrderByRankOrderAsc(...)` (`@EntityGraph`). |
| **Database Index Review** | AUDITED (No Migration Run) | Verified `quiz_sessions`, `answers`, and `v2_recommendations` indexes; documented recommended `CREATE INDEX` statements for `course_profiles` for a future approved migration. |
| **Concurrency & Duplicate Submit Safety** | HARDENED & VERIFIED | Added `@Lock(LockModeType.PESSIMISTIC_WRITE)` (`findByIdAndStudentForUpdate`) in `QuizSessionServiceImpl.submitSession(...)` to serialize concurrent submissions and reject duplicates (`IllegalStateException` -> `409`). |
| **Event Durability & Idempotency Audit** | AUDITED & VERIFIED | Evaluated `QuizSubmittedEvent` (`AFTER_COMMIT` + `REQUIRES_NEW`) and verified `V2RecommendationPersistenceService` idempotency (`existsByQuizSessionId`) and transaction isolation. |
| **Frontend Rendering & Request Check** | VERIFIED | Confirmed `Dashboard.jsx` parallelizes initial fetches (`Promise.all`), `Quiz.jsx` uses `useCallback`/`useRef`, and route bundles are code-split. |
| **Backend & Frontend Verification** | PASS | `mvn test` exited `0` (`195/195` passing); `npm run lint` (`0` warnings/errors) & `npm run build` exited `0`. |

---

## 2. Performance Audit

### 2.1 N+1 Query & Fetch Strategy Findings
1. **`QuizSessionServiceImpl.getSessionHistory()` (Fixed)**:
   - Previously executed `1` query for `findByStudentOrderByStartedAtDesc(student)` followed by `N` individual `answerRepository.countByQuizSession(session)` queries.
   - **Fix**: Added batch aggregate query `AnswerRepository.countAnswersByQuizSessions(@Param("sessions") List<QuizSession> sessions)` (`GROUP BY a.quizSession.id`) and mapped counts in memory, reducing `1 + N` queries to `2` constant queries.
2. **`V2RecommendationRepository.findByQuizSessionIdOrderByRankOrderAsc(Long quizSessionId)` (Fixed)**:
   - `V2Recommendation.course` and `V2Recommendation.courseProfile` are `FetchType.LAZY`. Calling `loadRecommendations(sessionId)` in `V2RecommendationPersistenceService` accessed `rec.getCourse().getName()` and `rec.getCourseProfile().getId()`, triggering lazy queries per row.
   - **Fix**: Added `@EntityGraph(attributePaths = {"course", "courseProfile"})` to `V2RecommendationRepository.findByQuizSessionIdOrderByRankOrderAsc`.
3. **Remaining Bounded Lookups (Acceptable)**:
   - `V2RecommendationOrchestrator` and `V2RecommendationPersistenceService.persistRecommendations` operate on `TOP_N = 5` ranked courses once per quiz submission (bounded constant $\le 5$).

### 2.2 Database Index Review (`V1`–`V14`)
- **`quiz_sessions`**: Indexed on `student_id` (`idx_quiz_sessions_student_id`), `status` (`idx_quiz_sessions_status`), `(student_id, status)` (`idx_quiz_sessions_student_status`), and `started_at` (`idx_quiz_sessions_started_at`) in `V1__init_schema.sql`.
- **`answers`**: Indexed on `quiz_session_id` (`idx_answers_quiz_session_id`) and `question_id` (`idx_answers_question_id`) in `V1__init_schema.sql`.
- **`v2_recommendations`**: Indexed on `quiz_session_id` (`idx_v2_recs_session_id`), `(quiz_session_id, rank_order)` (`uq_v2_rec_session_rank`), and `(quiz_session_id, course_id)` (`uq_v2_rec_session_course`) in `V13__add_v2_recommendations.sql`.
- **`course_profiles` (Missing Secondary Indexes — Documented Only)**: `V10__add_course_profiles.sql` defines `uq_course_version (course_id, version)` and `uq_active_course (active_course_id)` but has no dedicated index on `(course_id, status)` or `(status)`. Recommended for a future approved migration (not executed now):
  ```sql
  CREATE INDEX idx_course_profiles_course_status ON course_profiles (course_id, status);
  CREATE INDEX idx_course_profiles_status ON course_profiles (status);
  ```

### 2.3 Calculation & Payload Efficiency
- `CourseFitCalculator` and `CourseRecommendationRanker` (`TOP_N = 5`) run in $O(C)$ over active course profiles with bounded 5-item output.
- `V2RecommendationController` returns only the top 5 `CourseRecommendationExplanation` DTOs without exposing raw `FeatureSnapshot` blobs.

### 2.4 Frontend Rendering & Request Efficiency
- `Dashboard.jsx` parallelizes `dashboardService.getDashboardData()` and `quizService.getHistory()` via `Promise.all`, fetching V2 recommendations only when a completed/scored `latestQuizSession` exists.
- `Quiz.jsx` uses `useCallback` and `useRef` to manage question fetching and answer timing without unnecessary re-fetch loops.
- `AppRoutes.jsx` uses `React.lazy` + `Suspense` code splitting across all 9 page routes.

---

## 3. Reliability, Concurrency & Event Listener Report

### 3.1 Concurrent & Duplicate Submissions
- Previously, `QuizSessionServiceImpl.submitSession(Long sessionId)` loaded `QuizSession` via `findByIdAndStudent` without a row lock; two concurrent `POST /api/v1/quiz-sessions/{id}/submit` requests in `READ_COMMITTED` could both observe `status == IN_PROGRESS` before either committed.
- **Fix**: Added `QuizSessionRepository.findByIdAndStudentForUpdate` with `@Lock(LockModeType.PESSIMISTIC_WRITE)` (`SELECT ... FOR UPDATE`). Concurrent requests serialize at the row lock; the second request observes `status != IN_PROGRESS` and throws `IllegalStateException` (mapped to HTTP `409 Conflict`), preventing duplicate scoring, duplicate V1 recommendations, or duplicate event publication. Also updated missing-session lookup to `ResourceNotFoundException` (`404`).

### 3.2 `QuizSubmittedEvent` Durability Evaluation & Outbox Recommendation
- **Current Mechanism**: `QuizSessionServiceImpl.submitSession` publishes an in-memory Spring `QuizSubmittedEvent` handled by `QuizSubmittedEventListener.onQuizSubmitted(...)` with `@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)`. `V2RecommendationService.generateAndPersistRecommendations` runs in `Propagation.REQUIRES_NEW`, and listener exceptions are caught and logged so the committed `SCORED` quiz session and `FeatureSnapshot` are never rolled back.
- **Limitation**: Because `QuizSubmittedEvent` is in-memory, a JVM crash immediately after quiz commit (before `V2RecommendationPersistenceService` commits) or a transient DB error during `REQUIRES_NEW` leaves the session `SCORED` without persisted `v2_recommendations` (resulting in a safe empty `[]` response rather than an error).
- **Architectural Recommendation**: A full transactional outbox + broker (Kafka/RabbitMQ) is **not** warranted for this project's current scale and single-service architecture. Instead, if post-commit V2 recovery is needed in a future phase, a lightweight scheduled sweep (or admin/on-demand backfill) querying `SCORED` sessions that have a `FeatureSnapshot` but no `v2_recommendations` rows can safely invoke the already-idempotent `V2RecommendationService.generateAndPersistRecommendations(session)`.

### 3.3 Idempotency & Transaction Boundaries
- `V2RecommendationPersistenceService.persistRecommendations(...)` checks `v2RecommendationRepository.existsByQuizSessionId(session.getId())` before inserting, backed by DB unique constraints `uq_v2_rec_session_course` and `uq_v2_rec_session_rank`, making retries idempotent.

---

## 4. Optimizations Applied

1. `backend/src/main/java/com/edupath/ai/repository/V2RecommendationRepository.java`: Added `@EntityGraph(attributePaths = {"course", "courseProfile"})` on `findByQuizSessionIdOrderByRankOrderAsc`.
2. `backend/src/main/java/com/edupath/ai/repository/AnswerRepository.java`: Added `countAnswersByQuizSessions` batch `GROUP BY` query.
3. `backend/src/main/java/com/edupath/ai/repository/QuizSessionRepository.java`: Added `findByIdAndStudentForUpdate` with `@Lock(LockModeType.PESSIMISTIC_WRITE)`.
4. `backend/src/main/java/com/edupath/ai/service/impl/QuizSessionServiceImpl.java`: Replaced N+1 loop in `getSessionHistory()` with batch `countAnswersByQuizSessions` lookup, and switched `submitSession()` to `findByIdAndStudentForUpdate` + `ResourceNotFoundException`.

---

## 5. Regression Tests Added & Verification Results

### Regression Tests Added
- `backend/src/test/java/com/edupath/ai/service/impl/QuizSessionServiceImplV2IsolationTest.java`:
  - Updated `testSubmitSession_PublishesQuizSubmittedEventAfterV1` to use `findByIdAndStudentForUpdate`.
  - Added `testSubmitSession_DuplicateSubmissionRejectedWithoutReRunningScoringOrRecommendations`: Verifies submitting a non-`IN_PROGRESS` session throws `IllegalStateException` without re-running scoring, V1 recommendations, or publishing `QuizSubmittedEvent`.
  - Added `testGetSessionHistory_UsesBatchAnswerCountQuery`: Verifies `getSessionHistory()` uses `countAnswersByQuizSessions` and never calls per-session `countByQuizSession`.

### Verification Results
- **Backend Maven Test Suite**:
  - Command: `cmd /c "C:\Users\rampa\apache-maven-3.9.9\bin\mvn.cmd test"` (in `backend/`)
  - Result: **Exit code `0`** — `Tests run: 195, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`).
- **Frontend Lint & Build**:
  - Command: `cmd /c "npm run lint && npm run build"` (in `EduPath-Ai-main/frontend/`)
  - Result: **Exit code `0`** — `oxlint`: `Found 0 warnings and 0 errors` (`40` files); `vite build`: `✓ built in 787ms`.

---

## 6. Guardrail Confirmation

- No Flyway migrations were executed and `V1`–`V15` were not modified.
- No `CourseProfile`s were activated in MySQL (all 5 pilot profiles remain in `REVIEW` status).
- Frozen `CourseFit` formula and weights (`0.30 / 0.25 / 0.20 / 0.15 / 0.10`) were **not** modified.
- No external infrastructure (Kafka, RabbitMQ, Redis) was added.
- **Ready for Phase 2F-61 (Complete System Integration Testing)** upon user approval.
