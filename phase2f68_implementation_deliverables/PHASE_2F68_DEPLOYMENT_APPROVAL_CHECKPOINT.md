# Phase 2F-68: Deployment Approval Checkpoint Report

## Status Table

| Task | Status | Evidence |
| :--- | :--- | :--- |
| **Step 68.1 — Inspect Deployment Configuration** | **PASSED** | Verified [`application.yml`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/backend/src/main/resources/application.yml), [`application-prod.yml`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/backend/src/main/resources/application-prod.yml), [`backend/.env.example`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/backend/.env.example), [`frontend/.env.example`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/frontend/.env.example), [`CorsConfig.java`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/backend/src/main/java/com/edupath/ai/config/CorsConfig.java), [`SecurityConfig.java`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/backend/src/main/java/com/edupath/ai/config/SecurityConfig.java), [`JwtService.java`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/backend/src/main/java/com/edupath/ai/security/JwtService.java), [`api.js`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/frontend/src/services/api.js), [`vite.config.js`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/frontend/vite.config.js), and [`.gitignore`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/.gitignore). |
| **Step 68.2 — Verify Environment Variables** | **PASSED** | All production secrets externalized in `application-prod.yml` (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `CORS_ALLOWED_ORIGINS`); `JWT_SECRET` has no fallback in `prod`; zero secrets in `frontend/.env.example` (`VITE_API_BASE_URL` only). |
| **Step 68.3 — Deployment Architecture & Hosting Plan** | **READY** | Minimal 3-tier architecture (Static SPA + Spring Boot JAR + Managed MySQL 8.0), no Kafka/Redis/extra infrastructure. |
| **Step 68.4 — Pre-Deployment Verification** | **PASSED (WITH BLOCKER NOTED)** | `backend/target/edupath-ai-1.0.0-SNAPSHOT.jar` (`56,262,254` bytes) and `frontend/dist/index.html` (`851` bytes) verified up to date; `git ls-files` scan (`401` files) found `0` `.env`/key files; blocker flagged: `0` `ACTIVE` `CourseProfile`s (`5` in `REVIEW`). |
| **Step 68.5 — Approval Checkpoint** | **AWAITING APPROVAL** | No cloud resources provisioned, no remote push, no deployment executed. |

---

## 1. Deployment Architecture

EduPath AI uses a minimal 3-tier production architecture with zero extra middleware (no Kafka, RabbitMQ, or Redis):
- **Frontend Tier**: Static React + Vite + Tailwind CSS SPA (`frontend/dist/`) served over HTTPS CDN with SPA fallback routing (`/* -> /index.html`).
- **Backend Tier**: Spring Boot 3.2.5 (`Java 17`, `edupath-ai-1.0.0-SNAPSHOT.jar`) running with `--spring.profiles.active=prod`, stateless JWT auth, CORS restricted to `CORS_ALLOWED_ORIGINS`, and `/actuator/health` (`show-details: never`) for load-balancer health checks.
- **Database Tier**: Managed MySQL 8.0 with TLS (`useSSL=true&requireSSL=true`), Flyway `V1`–`V16` migrations (`clean-disabled: true`), and Hibernate `ddl-auto: validate` (`open-in-view: false`).

## 2. Hosting Providers

| Tier | Recommended Provider(s) | Notes |
| :--- | :--- | :--- |
| **Frontend (Static SPA)** | **Vercel** or **Netlify** | Automatic HTTPS, global CDN, native Vite `dist/` support, SPA rewrite rule. |
| **Backend (Spring Boot JAR)** | **Render** (`Starter` always-on) or **Railway** | Runs `java -jar target/edupath-ai-1.0.0-SNAPSHOT.jar`, health-checks `/actuator/health`, captures `stdout`/`stderr` logs. |
| **Database (Managed MySQL 8.0)** | **Railway MySQL**, **Aiven MySQL**, or **AWS RDS (`db.t4g.micro`)** | SSL/TLS connections, automated daily snapshots, point-in-time/dump recovery. |

## 3. Configuration Requirements

- **Backend (`application-prod.yml`)**:
  - `spring.jpa.hibernate.ddl-auto: validate` (never `update` or `create`)
  - `spring.jpa.open-in-view: false`
  - `spring.flyway.enabled: true` and `spring.flyway.clean-disabled: true`
  - `management.endpoints.web.exposure.include: health` with `show-details: never` (`permitAll()` in `SecurityConfig`)
  - Logging: `com.edupath.ai: INFO`, `org.hibernate.SQL: WARN`, `org.hibernate.orm.jdbc.bind: WARN`, `show-sql: false`, `format_sql: false`
- **Frontend (`frontend/`)**:
  - `api.js` reads `import.meta.env.VITE_API_BASE_URL` (must include `/api/v1`, e.g., `https://<backend-host>/api/v1`).
  - SPA fallback routing required (`vercel.json` rewrite or Netlify `_redirects`) so client routes (`/login`, `/dashboard`, `/quiz`, `/admin/course-profiles`) do not 404 on refresh.

## 4. Environment Variables (Backend vs. Frontend)

### Backend (Server-Only Secrets & Config)
| Variable | Purpose | Required |
| :--- | :--- | :--- |
| `SPRING_PROFILES_ACTIVE` | Activates `application-prod.yml` (`prod`) | Yes |
| `PORT` | HTTP server port (defaults to `8080`) | Optional |
| `DB_URL` | TLS-enabled JDBC URL (`jdbc:mysql://<host>:3306/edupath_ai?useSSL=true&requireSSL=true&serverTimezone=Asia/Kolkata`) | Yes |
| `DB_USERNAME` | Production MySQL username | Yes |
| `DB_PASSWORD` | Production MySQL password (secret) | Yes |
| `JWT_SECRET` | Cryptographically random 256-bit+ signing key (no default fallback in `prod`) | Yes |
| `JWT_EXPIRATION_MS` | Access token TTL in ms (default `900000` / 15m) | Optional |
| `JWT_REFRESH_EXPIRATION_MS` | Refresh token TTL in ms (default `604800000` / 7d) | Optional |
| `CORS_ALLOWED_ORIGINS` | Comma-separated production frontend origin(s), e.g., `https://edupath-ai.vercel.app` | Yes |

### Frontend (Public Build-Time Config Only — Zero Secrets)
| Variable | Purpose | Required |
| :--- | :--- | :--- |
| `VITE_API_BASE_URL` | Public backend API base URL including `/api/v1` suffix | Yes |

## 5. Estimated Monthly Costs

| Stack Option | Frontend | Backend | MySQL 8.0 | Total / Month |
| :--- | :--- | :--- | :--- | :--- |
| **Hobby / Free-Tier Mix** | Vercel/Netlify (`$0`) | Render Free (`$0`, cold starts) | Aiven Free (`$0`) | **`$0/month`** |
| **Recommended Always-On Pilot** | Vercel/Netlify (`$0`) | Render Starter (`$7`) or Railway (`~$5–$10`) | Railway MySQL (`~$5`) or AWS RDS `db.t4g.micro` (`~$12–$15`) | **`$10–$22/month`** |

## 6. Database Migration Plan (`V1`–`V16`)

1. Provision an empty MySQL 8.0 database (`edupath_ai`, `utf8mb4_unicode_ci`) with TLS enforced.
2. On first backend startup (`SPRING_PROFILES_ACTIVE=prod`), Flyway automatically executes `V1` through `V16` in order:
   - `V1`–`V7`: Core schema, rules, V1 questions, initial courses.
   - `V8`–`V13`: V2 schema extensions, `V9` 63-question university bank, `V10`–`V12` pilot courses/profiles/pathways, `V13` `v2_recommendations`.
   - `V14`: Pilot `CourseProfile` provenance normalization.
   - `V15`: RIASEC (`UNI-PER-*`) & `UNI-MR-01` option metadata repair.
   - `V16`: Non-personality (`UNI-INT-*`, `UNI-STU-*`, `UNI-SIT-*`) `options_json` repair.
3. Hibernate validates the resulting schema (`ddl-auto: validate`) and fails fast on any mismatch.
4. `flyway.clean-disabled: true` prevents accidental destructive resets.

## 7. Backup & Restore Strategy

- **Automated Snapshots**: Enable daily automated snapshots on the managed MySQL provider with at least 7-day retention.
- **Pre-Migration Logical Dump**: Before any future schema migration (`V17+`), run:
  `mysqldump --single-transaction --routines --triggers --ssl-mode=REQUIRED -h <host> -u <user> -p edupath_ai > edupath_ai_pre_release.sql`
- **Restore Verification**: Restore into a temporary schema (`edupath_ai_restore_check`) and verify `flyway_schema_history`, `questions` (`63` active), and `course_profiles` row counts before promoting.

## 8. Exact Deployment Commands

### Backend Build & Start
```bash
# Build & test (run in backend/)
mvn clean package

# Start in production (with env vars injected by host)
java -jar target/edupath-ai-1.0.0-SNAPSHOT.jar --spring.profiles.active=prod
```

### Frontend Build
```bash
# Lint & build static bundle (run in frontend/)
npm ci
npm run lint && npm run build
# Publish directory: frontend/dist/
```

## 9. Rollback Plan

1. **Application Rollback**: Re-deploy the previous known-good Git commit / JAR artifact on Render/Railway and previous deployment on Vercel/Netlify (instant CDN rollback).
2. **Database Rollback**: Because Flyway migrations are forward-only (`clean-disabled: true`), restore the pre-deployment MySQL snapshot or `mysqldump` backup if a schema change causes regression, then redeploy the matching previous backend JAR.

## 10. Risks & Pre-Deployment Prerequisites

1. **CRITICAL BLOCKER — Zero `ACTIVE` `CourseProfile`s**: All 5 pilot `CourseProfile`s (`id=1..5`) are currently in `REVIEW` status (`0` `ACTIVE`). Human SMEs must review (`APPROVED`) and an Admin must activate them via `/admin/course-profiles` before students can receive live V2 course recommendations in Step 68.7 smoke testing.
2. **Production Secrets**: `JWT_SECRET` must be a newly generated 256-bit+ random secret (never reuse dev/test keys), and `DB_PASSWORD` must be a strong managed credential.
3. **CORS Origin Alignment**: `CORS_ALLOWED_ORIGINS` must match the exact deployed HTTPS frontend origin (no trailing slash).
