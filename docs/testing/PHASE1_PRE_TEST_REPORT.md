# Phase 1: Project Inspection & Pre-Test Preparation Report

## 1. Environment & Configuration
- **Java**: `21.0.11` LTS
- **Node.js / npm**: `v24.21.0` / `11.19.0`
- **Browser Automation**: Google Chrome (`C:\Program Files\Google\Chrome\Application\chrome.exe`) and Microsoft Edge (`C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe`) available.
- **Backend Configuration**:
  - Startup command: `mvn spring-boot:run` or `java -jar target/edupath-ai-1.0.0-SNAPSHOT.jar` (active profile `dev` in `application.yml`).
  - Configured port: `8080`.
  - Database: `jdbc:mysql://127.0.0.1:3306/edupath_ai` (`application-dev.yml`), Hibernate `ddl-auto: validate`, `open-in-view: false`.
  - CORS: `http://localhost:5173,http://localhost:3000`.
- **Frontend Configuration**:
  - Startup command: `npm run dev` (Vite dev server on `http://localhost:5173`).
  - API Base URL (`frontend/src/services/api.js`): `import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api/v1'`.

## 2. Database & Migration State (`edupath_ai`)
- **Flyway History**: `V1` through `V16` all applied (`success = 1`, 16 migrations total).
- **Active Question Bank (`questions WHERE active = 1`)**: `63` total:
  - `APTITUDE`: 12
  - `INTEREST`: 14
  - `PERSONALITY_RIASEC`: 12
  - `STUDY_PERFORMANCE`: 9
  - `SITUATIONAL`: 8
  - `MENTAL_READINESS`: 4
  - `EXTERNAL_INFLUENCE`: 4
- **CourseProfiles**: `5` pilot profiles in `REVIEW` status (`0` `ACTIVE`).
- **Admin Accounts**: `0` `ADMIN` accounts currently exist in `students`.

## 3. Startup Observations
- No startup blockers identified in configuration prior to launch. Proceeding to Phase 2 (Start Backend & Frontend on Localhost).
