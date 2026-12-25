# Phase 2F-63: Deployment Preparation Report

## 1. Status Table

| Task | Status | Evidence |
| :--- | :--- | :--- |
| **Production Profile (`application-prod.yml`)** | CREATED | Externalizes `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` (no fallback), `CORS_ALLOWED_ORIGINS`, `ddl-auto: validate`, `flyway.clean-disabled: true`. |
| **Health Check Endpoint (`spring-boot-starter-actuator`)** | ADDED | Added `spring-boot-starter-actuator` to `backend/pom.xml`; `/actuator/health` exposed with `show-details: never` (`permitAll()` in `SecurityConfig`). |
| **Environment Templates & `.gitignore`** | CREATED | Added `backend/.env.example`, `EduPath-Ai-main/frontend/.env.example`, and root `.gitignore` (no real secrets committed). |
| **Backend Production Package (`mvn clean package`)** | PASS | Exit code `0` (`Tests run: 197, Failures: 0, Errors: 0, Skipped: 0`; executable JAR `backend/target/edupath-ai-1.0.0-SNAPSHOT.jar`). |
| **Frontend Production Build (`npm run lint && npm run build`)** | PASS | Exit code `0` (`oxlint`: `0` warnings/errors; `vite build`: `✓ built in 1.81s`, `dist/` generated). |
| **No-Deploy / DB / Formula Guardrails** | VERIFIED | No cloud deployment executed; no Flyway migrations run; all 5 pilot `CourseProfile`s remain `REVIEW`; `CourseFit` weights untouched. |

---

## 2. Production Configuration Summary (12 Areas)

1. **Environment Variables**: Template files `backend/.env.example` (`SPRING_PROFILES_ACTIVE=prod`, `PORT`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `JWT_EXPIRATION_MS`, `JWT_REFRESH_EXPIRATION_MS`, `CORS_ALLOWED_ORIGINS`) and `EduPath-Ai-main/frontend/.env.example` (`VITE_API_BASE_URL`).
2. **Database Configuration**: `application-prod.yml` configures MySQL 8 (`com.mysql.cj.jdbc.Driver`), `open-in-view: false`, `ddl-auto: validate`, and TLS-enabled `DB_URL` template (`useSSL=true&requireSSL=true`).
3. **Credentials & Secrets Management**: Zero hardcoded passwords or secrets in `application-prod.yml` or `.env.example`; real secrets must be injected via the hosting platform's secret manager / environment variables.
4. **JWT Security**: `edupath.jwt.secret: ${JWT_SECRET}` has **no** default fallback in `prod` (app fails fast on startup if missing); default access token TTL `900000ms` (15m), refresh TTL `604800000ms` (7d).
5. **CORS**: `edupath.cors.allowed-origins: ${CORS_ALLOWED_ORIGINS}` restricts cross-origin requests to explicit production frontend origins.
6. **Backend Artifact**: Executable Spring Boot fat JAR built at `backend/target/edupath-ai-1.0.0-SNAPSHOT.jar` (`java -jar edupath-ai-1.0.0-SNAPSHOT.jar --spring.profiles.active=prod`).
7. **Frontend Artifact**: Static Vite production bundle built in `EduPath-Ai-main/frontend/dist/` (`api.js` reads `VITE_API_BASE_URL`, which must include the `/api/v1` suffix).
8. **Flyway Migration Strategy**: `spring.flyway.enabled: true` and `spring.flyway.clean-disabled: true` in `application-prod.yml`. Migrations `V1`–`V15` run automatically in order on startup against a fresh or pre-migrated schema; destructive `clean` is disabled.
9. **Logging**: `com.edupath.ai: INFO`, `org.hibernate.SQL: WARN`, `org.hibernate.orm.jdbc.bind: WARN`, `show-sql: false`, `format_sql: false` — prevents SQL parameter or sensitive payload logging in production.
10. **Error Monitoring**: `GlobalExceptionHandler` sanitizes unhandled `500` responses to a generic client message while logging full stack traces server-side for log aggregation (e.g., Render/Railway/CloudWatch logs).
11. **Health Checks**: `spring-boot-starter-actuator` exposes `/actuator/health` (`permitAll()` in `SecurityConfig`) with `show-details: never` so load balancers can verify `{"status":"UP"}` without exposing internal DB/disk details.
12. **MySQL Backup & Restore Strategy**: Enable automated daily snapshots on the managed MySQL provider (minimum 7-day retention) plus a pre-release `mysqldump --single-transaction --routines --triggers` backup before applying any future schema migration (`V16+`).

---

## 3. Deployment Plan (Costs, Risks & Verification Checklist)

### 3.1 Recommended Student-Friendly / Low-Cost Hosting Options
- **Frontend (`dist/` static site)**: **Vercel** or **Netlify** (Free tier `$0/month` for personal/academic projects; automatic HTTPS & CDN).
- **Backend (Spring Boot Java 21/17 JAR)**: **Render** (`Starter` `$7/month` for always-on, or `$0` free tier with cold starts) or **Railway** (`~$5–$10/month` usage-based).
- **Managed MySQL 8.0**: **Railway MySQL** (`~$5/month`), **Aiven Free/Hobby MySQL** (`$0–$15/month`), or **AWS RDS `db.t4g.micro`** (`~$12–$15/month`, 12-month Free Tier eligible).
- **Estimated Total Monthly Cost**: **`$0–$20/month`** depending on free-tier vs. always-on selection.

### 3.2 Key Deployment Risks & Pre-Release Prerequisites
1. **Open Defect — `V9` Non-Personality `options_json` (Phase 2F-51 Defect #1)**: Malformed JSON in `UNI-INT-*`, `UNI-STY-*`, and `UNI-SJT-*` leaves `interest_profile_json`, `study_profile_json`, and `situational_profile_json` as `{}` in `FeatureSnapshot`. Once any `CourseProfile` is `ACTIVE`, `CourseFitCalculator.validateStudentCompleteness` will reject `{}` snapshots until a future approved `V16` data-repair migration fixes those `V9` rows.
2. **Pilot `CourseProfile` Governance**: All 5 pilot profiles remain in `REVIEW` (`0` `ACTIVE`). Human SME review (`APPROVED`) and explicit Admin activation are required before students see live V2 course rankings.
3. **Secret Strength**: Production `JWT_SECRET` must be at least 256 bits (32+ cryptographically random bytes).

### 3.3 Pre-Deployment & Post-Deployment Checklist
- **Pre-Deployment**:
  1. Provision MySQL 8.0 database and take baseline snapshot.
  2. Set all backend environment variables (`SPRING_PROFILES_ACTIVE=prod`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `CORS_ALLOWED_ORIGINS`).
  3. Set frontend `VITE_API_BASE_URL=https://<backend-host>/api/v1` and build `dist/`.
- **Post-Deployment**:
  1. `GET https://<backend-host>/actuator/health` -> verify `200` `{"status":"UP"}` (no details exposed).
  2. `GET https://<backend-host>/api/v1/questions` -> verify `200` (`63` active questions).
  3. Open frontend URL -> verify login/registration, CORS headers, and browser console clean.

---

## 4. Commands Executed, Exit Codes & Outputs

- `cmd /c "C:\Users\rampa\apache-maven-3.9.9\bin\mvn.cmd clean package"` (in `backend/`)
  - **Exit Code**: `0` (`BUILD SUCCESS`)
  - **Tests**: `Tests run: 197, Failures: 0, Errors: 0, Skipped: 0`
  - **Artifact**: `backend/target/edupath-ai-1.0.0-SNAPSHOT.jar`
- `cmd /c "npm run lint && npm run build"` (in `EduPath-Ai-main/frontend/`)
  - **Exit Code**: `0`
  - **Lint (`oxlint`)**: `Found 0 warnings and 0 errors` (`40` files)
  - **Build (`vite build`)**: `✓ built in 1.81s` (`dist/` generated)

---

## 5. Guardrail Confirmation

- No secrets, passwords, or production JWT keys were committed.
- No cloud deployment was executed.
- No Flyway migrations were run, no live MySQL records were modified, and all 5 pilot `CourseProfile`s remain in `REVIEW`.
- Frozen `CourseFit` weights/formula (`0.30 / 0.25 / 0.20 / 0.15 / 0.10`) were **not** modified.
- **Ready for Phase 2F-64 (Final Documentation and Project Completion)** upon user approval.
