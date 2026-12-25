# Phase 2F-67: Workspace Inspection & Cleanup Proposal

**Date**: December 25, 2026  
**Status**: Read-Only Audit Complete — **Awaiting Explicit Approval Before Any File Move, Deletion, or `git init`**

---

## 1. Status Table

| Task | Status | Evidence |
| :--- | :--- | :--- |
| **Step 67.1: Full Workspace & `.gitignore` Inspection** | COMPLETE | Scanned `c:\Users\rampa\Downloads\EduPath-Ai-main\`; confirmed `0` `.git` directories, inspected `.gitignore`, `backend/`, `EduPath-Ai-main/`, `docs/`, `backups/`, and `phase2f*` deliverables. |
| **Step 67.2: Categorized Cleanup List** | COMPLETE | Identified root-level Phase 2E scratch scripts/diffs, stale nested `EduPath-Ai-main/backend/` & `EduPath-Ai-main/docs/`, stray `backend/node_modules/`, build outputs (`target/`, `dist/`, `node_modules/`), and `backups/`. |
| **Step 67.3: Nested Frontend Analysis & Proposed Structure** | COMPLETE | Verified `EduPath-Ai-main/frontend/` is the active React app (`1.03 MB`, `84` source files); proposed clean root-level `frontend/` structure vs. keeping current layout. |
| **Guardrails Verification** | VERIFIED | Read-only only; zero files deleted/moved, `git init` not run, `V1`–`V16` & MySQL untouched. |

---

## 2. Full Workspace Inventory & `.gitignore` Verification

### 2.1 Top-Level Summary (`c:\Users\rampa\Downloads\EduPath-Ai-main\`)
- **Active Backend**: `backend/` (`0.99 MB` source, `210` files; contains `target/`, stray `node_modules/`, `application-prod.yml`, `.env.example`, `V1`–`V16`).
- **Nested Snapshot Folder**: `EduPath-Ai-main/` (`28.13 MB`, `347` files):
  - `EduPath-Ai-main/frontend/` (`1.03 MB`, `84` files; **active React 19 + Vite 8 frontend**, includes `node_modules/`, `dist/`, `.env`, `.env.example`).
  - `EduPath-Ai-main/backend/` (`0.99 MB`, `210` files; **stale duplicate** of an older backend snapshot).
  - `EduPath-Ai-main/docs/` (`25.86 MB`, `47` files; older university PDFs/audit docs).
  - `EduPath-Ai-main/` root files: `audit_results.md`, `audit_script.py`, `EduPath_AI_Final_Complete_Report.docx/.html`, `edupath_ai_question_bank_v3.json`, `README.md` (`5.7 KB`).
- **Documentation & Governance**: `README.md` (`15.1 KB`), `PROJECT_STATUS.md` (`2.2 KB`), `DEVELOPMENT_ROADMAP.md` (`2.8 KB`), `docs/` (`0.05 MB`, `4` files including `SYSTEM_DIAGRAMS.md`), `edupath_ai_university_question_bank_v2.json` (`118.1 KB`), and `phase2f46_*` through `phase2f66_*` deliverable folders.
- **Backups**: `backups/edupath_ai_pre_v16.sql` (`0.24 MB`).
- **Version Control**: **No `.git` directory** exists anywhere in the tree.

### 2.2 `.gitignore` & Credentials Check
- `.gitignore` currently excludes `.env`, `.env.*` (`!.env.example`), `backend/target/`, `EduPath-Ai-main/frontend/dist/`, `EduPath-Ai-main/frontend/node_modules/`, `node_modules/`, `dist/`, `backups/`, `*.log`, `.DS_Store`, `Thumbs.db`.
- If `EduPath-Ai-main/frontend/` is moved to `frontend/`, `.gitignore` should be updated to `frontend/dist/` and `frontend/node_modules/`.
- **Local Dev Credentials Note**: `backend/src/main/resources/application-dev.yml` contains local-only dev MySQL credentials (`root` / `groot`). `application-prod.yml` has **zero** hardcoded credentials (`${DB_USERNAME}`, `${DB_PASSWORD}`, `${JWT_SECRET}`).

---

## 3. Categorized Cleanup List (Proposed — Not Executed)

| Category | Exact Paths | Approx. Size | Proposed Action & Reason |
| :--- | :--- | :---: | :--- |
| **Root Scratch Scripts & Diffs (Phase 2E)** | `apply_corrections.py`, `assemble.py`, `audit_diffs.json`, `audit_script.py`, `diffs.txt`, `diffs3.txt`, `diffs4.txt`, `fix_apt_12.py`, `fix_sit.py`, `full_audit.py`, `full_audit2.py`, `full_audit3.py`, `generate_v9_fixed.py`, `plan_generator.py`, `test_parsed.json`, `validate.py`, `validate_corrections.py`, `verifier*.py`, `verify.py` | `~445 KB` | **Delete** (one-off Phase 2E migration-generation scripts superseded by committed `V9`/`V15`/`V16`). |
| **Stray `backend/node_modules/`** | `backend/node_modules/` | — | **Delete** (`backend/` is a Java/Maven project; `node_modules/` does not belong in `backend/`). |
| **Stale Nested Backend & Reports** | `EduPath-Ai-main/backend/`, `EduPath-Ai-main/audit_results.md`, `EduPath-Ai-main/audit_script.py`, `EduPath-Ai-main/README.md`, `EduPath-Ai-main/EduPath_AI_Final_Complete_Report.*`, `EduPath-Ai-main/edupath_ai_question_bank_v3.json` | `~1.3 MB` (+ `target/`) | **Delete** (superseded by root `backend/` and root `README.md`). |
| **Nested `EduPath-Ai-main/docs/`** | `EduPath-Ai-main/docs/` | `25.86 MB` | **Keep or Move to `docs/archive/`** (contains large university curriculum PDFs used as SME evidence). |
| **Build Artifacts & Local Backups** | `backend/target/`, `frontend/node_modules/`, `frontend/dist/`, `backups/edupath_ai_pre_v16.sql`, `EduPath-Ai-main/frontend/.env` | Generated / Local | **Keep on disk, Exclude via `.gitignore`** (never commit to Git). |

---

## 4. Nested `EduPath-Ai-main/` Analysis & Proposed Clean Structure

### Why It Exists
`EduPath-Ai-main/EduPath-Ai-main/` was created when an earlier project archive was extracted inside the root folder. Active backend development moved to root `backend/`, while active frontend development continued in `EduPath-Ai-main/frontend/`.

### Safety Assessment of Moving `EduPath-Ai-main/frontend/` -> `frontend/`
- **Safe**: Frontend imports use relative paths (`../services/api`, `./components/...`) and Vite config has no hardcoded parent directory references.
- Moving `EduPath-Ai-main/frontend/` -> `frontend/` (and updating `.gitignore`, `README.md`, and `PROJECT_STATUS.md` references) yields a clean, standard monorepo layout:

```text
EduPath-Ai-main/
├── .gitignore
├── README.md
├── PROJECT_STATUS.md
├── DEVELOPMENT_ROADMAP.md
├── edupath_ai_university_question_bank_v2.json
├── backend/                          # Active Spring Boot 3 + Flyway (V1–V16)
│   ├── .env.example
│   ├── pom.xml
│   └── src/
├── frontend/                         # Active React 19 + Vite 8 SPA (moved from EduPath-Ai-main/frontend/)
│   ├── .env.example
│   ├── package.json
│   └── src/
├── docs/                             # SYSTEM_DIAGRAMS.md + governance/evidence docs
├── phase2f46_* .. phase2f67_*        # Phase audit & implementation deliverables
└── backups/                          # Local only (.gitignored)
```

---

## 5. Exact Approval Required Before Execution

Please confirm:
1. Whether to **move `EduPath-Ai-main/frontend/` -> `frontend/`** and **delete** the stale `EduPath-Ai-main/backend/`, stray `backend/node_modules/`, and root Phase 2E scratch scripts (`apply_corrections.py`, `diffs*.txt`, `verifier*.py`, etc.).
2. Whether to **keep `EduPath-Ai-main/docs/`** (or move it to `docs/reference_pdfs/`) vs. delete it.
3. Whether to **initialize Git (`git init`)** and create a clean initial commit (excluding `.env`, `backups/`, `target/`, `node_modules/`, `dist/`).

**STOPPING HERE** — waiting for your explicit approval before modifying any files or running `git init`.
