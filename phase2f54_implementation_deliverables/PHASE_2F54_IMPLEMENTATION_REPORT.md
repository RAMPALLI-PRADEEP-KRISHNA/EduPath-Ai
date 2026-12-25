# Phase 2F-54: Admin CourseProfile Management Report

**Project**: EduPath AI  
**Phase**: 2F-54 (Admin CourseProfile Management)  
**Date**: December 21, 2026  
**Status**: Completed — Awaiting Approval Before Phase 2F-55  

---

## 1. Status Table

| Task | Status | Evidence |
|---|---|---|
| **Backend Admin Endpoints (All 10 Operations)** | Complete | Added `GET /api/admin/course-profiles`, `GET /api/admin/course-profiles/courses`, `GET /api/admin/course-profiles/course/{courseId}/history`, and `POST /api/admin/course-profiles/{id}/new-version` alongside existing create/edit/submit/review/unlock/activate/archive/active/review endpoints. |
| **Domain Exception Hardening (`400` / `404` / `409`)** | Complete | Added `ResourceNotFoundException` (`404`) and `IllegalStateException` (`409`) handlers in `GlobalExceptionHandler.java`; replaced generic `RuntimeException`s in `CourseProfileAdminService.java`. |
| **Backend Lifecycle & RBAC Tests** | Passed (`184/184`) | `mvn test` (`C:\Users\rampa\apache-maven-3.9.9\bin\mvn.cmd`) exited `0` (`Tests run: 184, Failures: 0, Errors: 0, Skipped: 0`). |
| **Admin Frontend UI (`AdminCourseProfiles.jsx`)** | Complete | Added `courseProfileAdminApi.js`, `AdminCourseProfiles.jsx`, JWT role extraction in `AuthContext.jsx`, `requiredRole="ADMIN"` in `ProtectedRoute.jsx`, `/admin/course-profiles` route in `AppRoutes.jsx`, and `ADMIN`-only nav link in `MainLayout.jsx`. |
| **Frontend Vite Production Build** | Passed | `npm install && npm run build` in `EduPath-Ai-main/frontend/` exited `0` (`vite v8.1.4`, `✓ built in 2.00s`). |
| **Live DB & Formula Guardrails** | Preserved | `0` pilot `CourseProfile`s activated (`5` remain `REVIEW`); `V1`–`V15` untouched; frozen `CourseFit` weights/formula (`0.30/0.25/0.20/0.15/0.10`) untouched. |

---

## 2. Admin API Verification Summary (All 10 Operations)

| # | Operation | Endpoint | Lifecycle / Rule Enforced |
|---|---|---|---|
| 1 | Create `CourseProfile` (`DRAFT`) | `POST /api/admin/course-profiles` | Starts in `DRAFT`; checks duplicate `(courseId, version)`. |
| 2 | View `CourseProfile`s (list & detail) | `GET /api/admin/course-profiles`, `GET /api/admin/course-profiles/{id}` | Lists all profiles; `404 Not Found` if ID missing. |
| 3 | Edit a `DRAFT` | `PUT /api/admin/course-profiles/{id}` | Rejects non-`DRAFT` profiles (`REVIEW`, `ACTIVE`, `ARCHIVED` immutable). |
| 4 | Create new version from existing profile | `POST /api/admin/course-profiles/{id}/new-version` | Clones weights into a new `DRAFT` with fresh `ProvenanceMetadata`; `409 Conflict` on duplicate version. |
| 5 | Submit for review | `POST /api/admin/course-profiles/{id}/submit` | `DRAFT -> REVIEW`; validates all 5 weight maps via `CourseProfileValidator`. |
| 6 | Review a profile | `POST /api/admin/course-profiles/{id}/review` | Records authenticated reviewer from JWT, evidence refs, rationale, and decision (`400` if missing fields, `409` if not `REVIEW`). |
| 7 | Approve / Reject (+ unlock) | `POST /api/admin/course-profiles/{id}/review`, `POST /api/admin/course-profiles/{id}/unlock-correction` | `APPROVED` enables activation; `REJECTED` can be unlocked back to `DRAFT` (preserving `previousReviews`). |
| 8 | Activate approved profile | `POST /api/admin/course-profiles/{id}/activate` | Requires `REVIEW` + `ReviewDecision.APPROVED` and enforces max 1 `ACTIVE` per `courseId` (`409 Conflict` otherwise). |
| 9 | Archive old profile | `POST /api/admin/course-profiles/{id}/archive` | `ACTIVE -> ARCHIVED` (`409 Conflict` if not `ACTIVE`); records `archivedBy` & `archivedAt`. |
| 10 | View historical versions for a course | `GET /api/admin/course-profiles/course/{courseId}/history` | Returns all versions for `courseId` ordered newest-first (`404` if course missing). |

---

## 3. Admin Frontend Verification Summary

- **`src/services/courseProfileAdminApi.js`**: Connects to `/api/admin/course-profiles` via Axios `api` instance (inheriting JWT `Authorization` header).
- **`src/contexts/AuthContext.jsx` & `src/layouts/ProtectedRoute.jsx`**: Extracts `role` from JWT payload and restricts `/admin/course-profiles` to `requiredRole="ADMIN"` (non-admins redirected to `/dashboard`).
- **`src/pages/AdminCourseProfiles.jsx`**: Provides status filters (`ALL`, `DRAFT`, `REVIEW`, `VALIDATED`, `ACTIVE`, `ARCHIVED`), profile list & detail view, course version history, Create Draft form, Edit Draft JSON weights form, Submit for Review, Review form (user-entered evidence/rationale/decision; no hardcoded reviewer IDs), Unlock Correction, Activate, Archive, and Create New Version, with loading, empty, and error states.

---

## 4. Lifecycle, Authorization & Build Results

- **Backend**: `cmd /c "C:\Users\rampa\apache-maven-3.9.9\bin\mvn.cmd test"` in `backend/`
  - Exit Code: `0` (`BUILD SUCCESS`, `46.168 s`)
  - **Tests run**: `184`, **Failures**: `0`, **Errors**: `0`, **Skipped**: `0`
  - Added tests in `CourseProfileAdminTest.java`: `adminCanListAllProfiles`, `studentAndUnauthenticatedCannotListAllProfiles`, `adminCanGetCourseHistory`, `adminCanCreateNewVersionFromExistingProfile`, `duplicateVersionCreationReturnsConflict`, `duplicateActiveProfileCannotBeActivated`, `missingProfileReturnsNotFound`, plus updated `409 Conflict` assertions for unapproved activation and invalid-state archiving.
- **Frontend**: `cmd /c "npm install && npm run build"` in `EduPath-Ai-main/frontend/`
  - Exit Code: `0` (`vite v8.1.4`, `2429 modules transformed`, `dist/assets/AdminCourseProfiles-DxMObW_M.js 16.13 kB`, `✓ built in 2.00s`).

---

## 5. Remaining Issues / Risks & Guardrail Confirmation

- **Admin User Seed**: Student registration creates `ROLE_STUDENT` accounts; an `ADMIN` account must exist in `students` to access `/admin/course-profiles` at runtime.
- **Frontend `403` Interceptor**: `src/services/api.js` clears `localStorage` and redirects to `/login` on `403` as well as `401` (will be reviewed in a later auth/UX hardening phase).
- **Guardrails Preserved**: Zero pilot `CourseProfile`s were activated in MySQL (all 5 remain `REVIEW`), no reviewer IDs or approvals were fabricated, and `CourseFit` weights/formula remain untouched.

Awaiting your approval before proceeding to **Phase 2F-55 (Student Dashboard Integration)**.
