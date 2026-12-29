# EduPath AI — Production Readiness Report

## 1. 15-Point Readiness Checklist

| # | Check | Status | Findings & Evidence |
| :---: | :--- | :--- | :--- |
| **1** | **Project Folder Structure** | **PASS** | Clean separation: `backend/` (Spring Boot 3.2.5 / Maven), `frontend/` (React 19 / Vite 8), `docs/`, `.gitignore`. |
| **2** | **Backend Production Build & JAR** | **PASS** | `backend/target/edupath-ai-1.0.0-SNAPSHOT.jar` (`56,270,013` bytes) built with `mvn clean package` (`15/15` tests passing, exit `0`). |
| **3** | **Frontend Production Build** | **PASS** | `npm run lint` (`oxlint`: `0` warnings, `0` errors on `40` files) + `npm run build` (`vite build` in `769ms`, `frontend/dist/` generated). |
| **4** | **Dynamic `PORT` Support** | **PASS** | [`application-prod.yml`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/backend/src/main/resources/application-prod.yml#L21-L22) binds `server.port: ${PORT:8080}`, supporting Railway's injected `PORT`. |
| **5** | **Config Files (`application.yml` / `application-prod.yml`)** | **PASS** | Project uses YAML (`application.yml`, `application-dev.yml`, `application-prod.yml`; no `.properties` files). Note: `application.yml` defaults `spring.profiles.active: dev`, so Railway MUST set `SPRING_PROFILES_ACTIVE=prod`. |
| **6** | **Required Environment Variables & Secrets** | **PASS** | Externalized in `application-prod.yml` and documented in `backend/.env.example` and `frontend/.env.example` (listed in Section 2). |
| **7** | **Database & Flyway Execution** | **PASS** | `flyway.enabled: true`, `flyway.clean-disabled: true`, `locations: classpath:db/migration`, `ddl-auto: validate`, `open-in-view: false`. `V1`–`V16` run automatically on a fresh MySQL 8 database. |
| **8** | **No Production Dependency on `localhost`** | **PASS** | `localhost` / `127.0.0.1` only appear in `application.yml` (`dev` default), `application-dev.yml`, and fallback defaults when `CORS_ALLOWED_ORIGINS` or `VITE_API_BASE_URL` are unset. Setting prod env vars overrides all of them. |
| **9** | **CORS Configuration** | **PASS** | [`CorsConfig.java`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/backend/src/main/java/com/edupath/ai/config/CorsConfig.java#L15-L29) applies `edupath.cors.allowed-origins` (`${CORS_ALLOWED_ORIGINS}` in `prod`) to `/api/**` (covering `/api/v1/**`, `/api/v2/**`, and `/api/admin/**`). |
| **10** | **JWT Secret & Token Expiration** | **PASS** | `edupath.jwt.secret: ${JWT_SECRET}` in `application-prod.yml` has **no** default fallback (fails fast if missing). Access TTL: `900000ms` (15m), Refresh TTL: `604800000ms` (7d). |
| **11** | **Sensitive Credentials in Git** | **PASS** | `git ls-files` scan (`426` tracked files) found `0` `.env` files (only `.env.example`), `0` `backups/`, `0` `target/`, `0` `node_modules/`, `0` `dist/`, and `0` private keys. |
| **12** | **Frontend API Base URL** | **PASS** | [`api.js`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/frontend/src/services/api.js#L4) and [`courseProfileAdminApi.js`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/frontend/src/services/courseProfileAdminApi.js#L4) both read `import.meta.env.VITE_API_BASE_URL` (must include `/api/v1` suffix). |
| **13** | **React Router Refresh / Deep-Link Handling** | **FIXED -> PASS** | **Problem**: `frontend/` had no Vercel SPA rewrite config, so refreshing `/dashboard`, `/quiz`, `/results`, `/v2-results`, or `/admin/course-profiles` on Vercel would return `404`. **Fix**: Added [`frontend/vercel.json`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/frontend/vercel.json) (`/(.*) -> /index.html`) and re-verified `npm run lint && npm run build`. |
| **14** | **Production Logging & Error Handling** | **PASS** | `application-prod.yml` sets `com.edupath.ai: INFO`, `org.hibernate.SQL: WARN`, `show-sql: false`, `format_sql: false`. [`GlobalExceptionHandler.java`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/backend/src/main/java/com/edupath/ai/config/GlobalExceptionHandler.java) sanitizes `500` responses. |
| **15** | **Health-Check Endpoint** | **PASS** | `spring-boot-starter-actuator` exposes `/actuator/health` (`permitAll()` in `SecurityConfig`) with `management.endpoint.health.show-details: never`. |

---

## 2. Required Environment Variables

### Backend (Railway Service Variables — Server-Only)
| Variable | Value / Format | Secret? |
| :--- | :--- | :---: |
| `SPRING_PROFILES_ACTIVE` | `prod` (required to override `dev` default in `application.yml`) | No |
| `PORT` | Injected automatically by Railway (`application-prod.yml` uses `${PORT:8080}`) | No |
| `DB_URL` | `jdbc:mysql://<MYSQLHOST>:<MYSQLPORT>/<MYSQLDATABASE>?useSSL=true&requireSSL=true&serverTimezone=Asia/Kolkata` | No |
| `DB_USERNAME` | Managed MySQL username (e.g., Railway `${{MySQL.MYSQLUSER}}`) | Yes |
| `DB_PASSWORD` | Managed MySQL password (e.g., Railway `${{MySQL.MYSQLPASSWORD}}`) | Yes |
| `JWT_SECRET` | Newly generated 256-bit+ (32+ random bytes) signing secret | **Yes** |
| `CORS_ALLOWED_ORIGINS` | Exact Vercel production origin, e.g., `https://edupath-ai.vercel.app` (no trailing slash) | No |
| `JWT_EXPIRATION_MS` | Optional (defaults to `900000` = 15 minutes) | No |
| `JWT_REFRESH_EXPIRATION_MS` | Optional (defaults to `604800000` = 7 days) | No |

### Frontend (Vercel Environment Variables — Public Build-Time Only)
| Variable | Value / Format | Secret? |
| :--- | :--- | :---: |
| `VITE_API_BASE_URL` | `https://<your-railway-backend-domain>/api/v1` (must include `/api/v1`) | No |

---

## 3. Configuration Changes Applied
- Created [`frontend/vercel.json`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/frontend/vercel.json) to rewrite all SPA routes (`/(.*)`) to `/index.html` on Vercel so page refreshes and deep links do not return HTTP `404`.

---

## 4. Exact Build & Start Commands

### Backend (Railway — Root Directory: `backend`)
- **Build Command**: `mvn clean package -DskipTests` *(or `mvn clean package` if MySQL test DB is attached; locally verified `15/15` passing)*
- **Start Command**: `java -jar target/edupath-ai-1.0.0-SNAPSHOT.jar --spring.profiles.active=prod`
- **Health Check Path**: `/actuator/health` (expects HTTP `200` `{"status":"UP"}`)

### Frontend (Vercel — Root Directory: `frontend`)
- **Framework Preset**: `Vite`
- **Install Command**: `npm ci`
- **Build Command**: `npm run build`
- **Output Directory**: `dist`

---

## 5. Database Setup Requirements (Railway MySQL 8)
1. Provision a MySQL 8.0 service (`utf8mb4_unicode_ci`).
2. On first backend startup with `SPRING_PROFILES_ACTIVE=prod`, Flyway will automatically execute `V1` through `V16` (including `63` active V2 questions and `5` pilot `CourseProfile`s in `REVIEW` status).
3. Enable automated backups/snapshots before promoting any future migrations (`V17+`).

---

## 6. Remaining Manual Decisions (Before Go-Live)
1. **Pilot `CourseProfile` Governance (`0` `ACTIVE` on Fresh Production DB)**: On a fresh production MySQL database, `V11`/`V14` seeds all `5` pilot `CourseProfile`s in `REVIEW` status. Genuine human SMEs must review (`APPROVED`) and an authorized Admin must activate them via `/admin/course-profiles` before students receive live V2 course rankings.
2. **Initial Production `ADMIN` Account**: Flyway does not seed a default `ADMIN` account (`V12` defaults `role` to `STUDENT`). Decide which production account will be promoted to `ADMIN` after initial registration.
3. **Production `JWT_SECRET` & Domain**: Generate a fresh 256-bit+ `JWT_SECRET` and align `CORS_ALLOWED_ORIGINS` (Railway) with the exact Vercel domain and `VITE_API_BASE_URL` (Vercel) with the exact Railway domain.
