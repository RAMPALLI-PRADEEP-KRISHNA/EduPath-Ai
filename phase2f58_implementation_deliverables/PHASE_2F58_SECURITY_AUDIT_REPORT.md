# Phase 2F-58: Authentication and Security Audit Report

## 1. Status Summary

| Area | Status | Notes |
| :--- | :--- | :--- |
| **Password Hashing** | PASS | `AuthServiceImpl` uses `PasswordEncoder` (`BCryptPasswordEncoder`) for hashing and verification. |
| **JWT Security** | PASS (Dev Fallback Flagged) | `JwtService` uses HMAC-SHA (`Keys.hmacShaKeyFor`) with subject, `role` claim, and expiration validation. Prod externalization of `JWT_SECRET` deferred to Phase 2F-63. |
| **RBAC & Student Ownership** | PASS | `/api/admin/**` requires `ROLE_ADMIN`; student endpoints enforce ownership via `findByIdAndStudent(sessionId, student)`. |
| **SQL Injection Prevention** | PASS | Zero matches for `createNativeQuery`, `Statement`, `executeQuery`, or `@Query` across backend source; all queries use Spring Data JPA parameterized methods. |
| **Error Handling & Info Leakage** | FIXED | `AuthServiceImpl` updated (`409`/`401`), missing/unowned session lookups updated (`404`), and unhandled `RuntimeException` `500` responses sanitized in `GlobalExceptionHandler`. |
| **CORS Configuration** | PASS | `CorsConfig` uses explicit origins from `edupath.cors.allowed-origins` (`http://localhost:5173,http://localhost:3000`) with `allowCredentials(true)`; no wildcard `*`. |
| **Frontend Auth & Routing** | PASS | `AuthContext`, `ProtectedRoute`, `api.js`, and `MainLayout` properly enforce JWT `role`, guard `/admin/course-profiles`, handle `401` logout/redirect, and handle `403` without logout. |
| **Security Regression Suite** | PASS | 6 new tests in `SecurityAuditRegressionTest` + full suite (`193/193` backend tests passing, `npm run build` green). |

---

## 2. Backend & Frontend Security Audit Findings

### 2.1 Backend Security Audit
1. **Authentication & Password Hashing (`AuthServiceImpl.java`)**:
   - Passwords are encoded via `passwordEncoder.encode(...)` (`BCryptPasswordEncoder`) and verified via `passwordEncoder.matches(...)`.
   - **Defect Fixed**: Duplicate email registration previously threw a generic `RuntimeException("Email already exists")`, and invalid login credentials threw a generic `RuntimeException("Invalid credentials")`, both mapping to HTTP `500`. Updated to `IllegalStateException` (HTTP `409 Conflict`) and `BadCredentialsException` (HTTP `401 Unauthorized`).
2. **JWT Token Validation (`JwtService.java`, `JwtAuthenticationFilter.java`, `SecurityConfig.java`)**:
   - `JwtService` signs and verifies tokens using HMAC-SHA (`Keys.hmacShaKeyFor`), validates expiration in `extractAllClaims`, and binds `subject` (email) and `role`.
   - `JwtAuthenticationFilter` validates Bearer tokens via `jwtService.isTokenValid(token)` and populates `ROLE_<role>` in `SecurityContextHolder`.
   - `SecurityConfig` configures stateless sessions (`SessionCreationPolicy.STATELESS`), returns `401` (`HttpServletResponse.SC_UNAUTHORIZED`) on unauthenticated requests, requires `ROLE_ADMIN` for `/api/admin/**`, permits `/api/v1/auth/**`, `/api/v1/questions/**`, `/actuator/health`, `/error`, and requires authentication for `.anyRequest()`.
3. **Authorization & Resource Ownership**:
   - `RecommendationController` / `RecommendationServiceImpl`, `V2RecommendationController`, and `FeedbackController` enforce student ownership via `quizSessionRepository.findByIdAndStudent(sessionId, student)`.
   - `AdminRuleController` and `CourseProfileAdminController` sit under `/api/admin/**`, protected by `ROLE_ADMIN`.
   - **Defect Fixed**: `V2RecommendationController` and `RecommendationServiceImpl` previously threw generic `RuntimeException("Quiz session not found")` (HTTP `500`) on missing or unowned sessions. Updated to `ResourceNotFoundException` (HTTP `404 Not Found`).
4. **Error Handling & Stack/SQL Leakage (`GlobalExceptionHandler.java`)**:
   - **Defect Fixed**: Unhandled `RuntimeException` previously returned `ex.getMessage()`, risking exposure of internal/SQL exception details. Sanitized HTTP `500` responses to `"An unexpected internal error occurred. Please try again later."`.
5. **SQL Injection Scan**:
   - Scanned backend Java sources for `createNativeQuery`, `Statement`, `executeQuery`, and `@Query` -> **0 matches**. All data access uses parameterized Spring Data JPA repository methods.
6. **CORS & Secrets Scan**:
   - `CorsConfig.java` reads explicit allowed origins from `edupath.cors.allowed-origins` (`http://localhost:5173,http://localhost:3000` in `application.yml`).
   - `application.yml` uses `${JWT_SECRET:change-me-to-a-secure-secret-key-at-least-256-bits-long}` (safe dev fallback; must be overridden via environment variables in production).

### 2.2 Frontend Security Audit
- **`AuthContext.jsx`**: Extracts JWT `role` cleanly and manages auth state.
- **`ProtectedRoute.jsx`**: Enforces `requiredRole="ADMIN"` on `/admin/course-profiles` and authenticated access on protected student routes.
- **`api.js`**: Attaches Bearer token; handles `401` by clearing auth state and redirecting to `/login`; handles `403` by flagging `error.accessDenied = true` without logging the user out.
- **`MainLayout.jsx`**: Conditionally renders navigation links based on authenticated role.

---

## 3. Code Changes & Regression Tests

### Modified Production Files
- `backend/src/main/java/com/edupath/ai/service/impl/AuthServiceImpl.java`: Replaced generic `RuntimeException` with `IllegalStateException` (`409`) for duplicate email and `BadCredentialsException` (`401`) for invalid credentials.
- `backend/src/main/java/com/edupath/ai/config/GlobalExceptionHandler.java`: Sanitized unhandled `RuntimeException` HTTP `500` message.
- `backend/src/main/java/com/edupath/ai/controller/V2RecommendationController.java`: Replaced `RuntimeException` with `ResourceNotFoundException` (`404`) for missing/unowned quiz sessions.
- `backend/src/main/java/com/edupath/ai/service/impl/RecommendationServiceImpl.java`: Replaced `RuntimeException` with `ResourceNotFoundException` (`404`) for missing/unowned quiz sessions.

### Security Regression Tests
- Created `backend/src/test/java/com/edupath/ai/security/SecurityAuditRegressionTest.java` (6 tests):
  1. Unauthenticated access to protected endpoints returns `401`.
  2. Expired JWT returns `401`.
  3. Tampered/malformed JWT returns `401`.
  4. Student A accessing Student B's session answers, V1 recommendations, or V2 recommendations is blocked (`404`).
  5. Student accessing `/api/admin/**` endpoints returns `403`.
  6. Unauthorized `CourseProfile` activation returns `401`/`403`.
- Updated `backend/src/test/java/com/edupath/ai/controller/V2RecommendationIntegrationTest.java`: Updated `testAuthenticatedNonOwner_Rejected` to expect `404 Not Found` (matching the new `ResourceNotFoundException` contract).
- Preserved `backend/src/test/java/com/edupath/ai/security/RoleAuthorizationTest.java`: Retained `.andExpect(status().isInternalServerError())` where the transient mock `Student` (`id=null`) passes `401`/`403` RBAC and triggers a downstream Hibernate exception.

---

## 4. Verification Results

- **Backend Maven Test Suite**:
  - Command: `cmd /c "C:\Users\rampa\apache-maven-3.9.9\bin\mvn.cmd test"` (in `backend/`)
  - Result: **Exit code `0`** — `Tests run: 193, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`).
- **Frontend Production Build**:
  - Command: `cmd /c "npm run build"` (in `EduPath-Ai-main/frontend/`)
  - Result: **Exit code `0`** — `✓ built in 689ms`.

---

## 5. Remaining Deployment Items (Deferred to Phase 2F-63)

- Externalize `JWT_SECRET` and production MySQL database credentials via environment variables / secret management rather than relying on `application.yml` dev fallbacks.

---

## 6. Guardrail Confirmation

- Frozen `CourseFit` formula and weights (`0.30 / 0.25 / 0.20 / 0.15 / 0.10`) were **not** modified.
- No `CourseProfile`s were activated in MySQL (all 5 pilot profiles remain in `REVIEW` status).
- No Flyway migrations were executed or modified.
- No secrets or production passwords were hardcoded.
