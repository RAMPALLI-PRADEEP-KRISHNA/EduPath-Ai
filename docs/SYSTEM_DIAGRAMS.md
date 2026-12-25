# EduPath AI — System Diagrams

All diagrams below match the implemented architecture, database schema (`V1`–`V15`), and runtime behavior.

---

## 1. Architecture Diagram

```mermaid
flowchart LR
    User["Student / Admin Browser"] --> SPA["React 19 + Vite SPA"]
    SPA -->|"Axios + JWT Bearer"| Security["Spring Security + JwtAuthenticationFilter"]
    Security --> Controllers["REST Controllers (/api/v1, /api/v2, /api/admin)"]
    Security --> Actuator["Actuator (/actuator/health)"]
    Controllers --> QuizSvc["QuizSession / Answer / ScoringEngine"]
    Controllers --> AdminSvc["CourseProfileAdminService"]
    Controllers --> V2Svc["V2RecommendationService"]
    QuizSvc -->|"AFTER_COMMIT Event"| Listener["QuizSubmittedEventListener"]
    Listener -->|"REQUIRES_NEW"| V2Svc
    V2Svc --> Orchestrator["V2RecommendationOrchestrator"]
    Orchestrator --> Fit["CourseFitCalculator + Ranker + ExplanationService"]
    QuizSvc --> JPA["Spring Data JPA / Hibernate 6"]
    AdminSvc --> JPA
    V2Svc --> JPA
    JPA --> MySQL[("MySQL 8.0 (edupath_ai)")]
```

---

## 2. Database ER Diagram

```mermaid
erDiagram
    students ||--o{ quiz_sessions : takes
    quiz_sessions ||--o{ answers : contains
    questions ||--o{ answers : answered_in
    quiz_sessions ||--|| feature_snapshots : produces
    quiz_sessions ||--o{ recommendations : generates_v1
    quiz_sessions ||--o{ v2_recommendations : generates_v2
    courses ||--o{ course_profiles : has_versions
    courses ||--o{ course_career_pathways : defines
    courses ||--o{ v2_recommendations : recommended_in
    course_profiles ||--o{ v2_recommendations : scored_with

    students {
        bigint id PK
        varchar email UK
        varchar role
    }
    quiz_sessions {
        bigint id PK
        bigint student_id FK
        varchar status
    }
    feature_snapshots {
        bigint id PK
        bigint session_id FK
        varchar assessment_version
        varchar scoring_version
    }
    courses {
        bigint id PK
        varchar name
        varchar category
    }
    course_profiles {
        bigint id PK
        bigint course_id FK
        varchar version
        varchar status
    }
    v2_recommendations {
        bigint id PK
        bigint quiz_session_id FK
        bigint course_id FK
        bigint course_profile_id FK
        int rank_order
        decimal course_fit
    }
```

---

## 3. Student Workflow Diagram

```mermaid
flowchart TD
    A["Register & Login (JWT)"] --> B["Update Student Profile"]
    B --> C["Start QuizSession (IN_PROGRESS)"]
    C --> D["Fetch 63 Active Questions"]
    D --> E["Answer & Auto-Save Progress"]
    E -->|"Optional Resume"| F["Load Saved Answers"]
    F --> E
    E --> G["Submit QuizSession (PESSIMISTIC_WRITE Lock)"]
    G --> H["ScoringEngine -> FeatureSnapshot (SCORED)"]
    H --> I["Publish QuizSubmittedEvent (AFTER_COMMIT)"]
    I --> J["V2RecommendationService (REQUIRES_NEW)"]
    J --> K["View Dashboard & V2 Explanations"]
```

---

## 4. Admin Workflow Diagram

```mermaid
stateDiagram-v2
    [*] --> DRAFT: Create Draft / New Version
    DRAFT --> DRAFT: Edit Weights
    DRAFT --> REVIEW: Submit (CourseProfileValidator)
    REVIEW --> REVIEW: Record APPROVED or REJECTED + Evidence
    REVIEW --> DRAFT: Unlock Correction (Only if REJECTED)
    REVIEW --> ACTIVE: Activate (Only if APPROVED)
    ACTIVE --> ARCHIVED: Archive Profile
    ARCHIVED --> [*]
```

---

## 5. CourseFit Calculation Diagram

```mermaid
flowchart LR
    FS["FeatureSnapshot V2"] --> Calc["CourseFitCalculator"]
    CP["ACTIVE CourseProfiles"] --> Calc
    Calc -->|"0.30"| Int["Interest Compatibility"]
    Calc -->|"0.25"| Apt["Aptitude Compatibility"]
    Calc -->|"0.20"| Ria["RIASEC Compatibility"]
    Calc -->|"0.15"| Stu["Study Pair Compatibility (100 - |S - C|)"]
    Calc -->|"0.10"| Sit["Situational Compatibility"]
    MR["Mental Readiness & External Influence (Excluded)"] -.->|"Diagnostic Only"| Exp["CourseRecommendationExplanationService"]
    Int --> Rank["CourseRecommendationRanker (TOP_N = 5)"]
    Apt --> Rank
    Ria --> Rank
    Stu --> Rank
    Sit --> Rank
    Rank -->|"Tie-Break: Fit DESC, Interest DESC, Aptitude DESC, CourseId ASC"| Exp
    Exp --> Persist["V2RecommendationPersistenceService"]
```

---

## 6. Assessment Scoring Flow Diagram

```mermaid
flowchart TD
    Ans["63 Session Answers"] --> Parse["Parse Options & mappingRaw"]
    Parse --> Scorers["DimensionScorers (Interest, Aptitude, Personality, Study, SJT, MR, EI)"]
    Scorers --> Opp["PersonalityScorer: Question-Level Opportunity Count"]
    Scorers --> End["PersonalityScorer: Selected-Only Endorsement Count"]
    Opp --> Tier{"4-Tier RIASEC Status"}
    End --> Tier
    Tier --> S1["SUFFICIENT_EVIDENCE"]
    Tier --> S2["LOW_EVIDENCE"]
    Tier --> S3["MEASURED_ZERO_PREFERENCE (0.00)"]
    Tier --> S4["UNMEASURED"]
    S1 --> Snap["Persist FeatureSnapshot (UNIVERSITY_V2 / 2.0)"]
    S2 --> Snap
    S3 --> Snap
    S4 --> Snap
```
