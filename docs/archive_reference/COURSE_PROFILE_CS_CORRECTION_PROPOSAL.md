# CourseProfile ID 1 (Computer Science) — Evidence-Based Correction Proposal

---

## 1. Executive Summary & Policy Notice

This document presents a proposed evidence-based correction table for **CourseProfile ID 1 (Computer Science, version 1.0)**, comparing the existing initial expert-baseline weights against an evidence-aligned profile derived from the Kalasalingam Academy of Research and Education (KARE) B.Tech CSE 2021 curriculum and academic regulations.

> ### MANDATORY POLICY NOTICE
> **NO AUTOMATIC APPLICATION OF CHANGES**: In accordance with Phase 2F-26 instructions, existing weights in the database remain strictly unchanged. These proposed weights are documentation artifacts submitted for human subject-matter expert (SME) and administrator review. They will NOT be applied until formal review approval is granted via the governance API (`POST /api/admin/course-profiles/1/review`).

---

## 2. Weight Comparison & Proposed Correction Table

### 2.1 Interest Dimensions (12 Dimensions, $\sum = 1.0000$)

| Dimension | Existing Weight | Proposed Weight | Evidence-Based Justification |
|---|---|---|---|
| **Technology & Computing** | 0.5000 | **0.4000** | Core computing represents 52 credits (32.5%) of the 160-credit degree. 40% remains the dominant dimension while freeing headroom for required creative and communication dimensions. |
| **Data & Analytics** | 0.3000 | **0.2500** | Machine learning and DBMS are core, and Data Analytics is an elective stream. 25% provides strong representation without crowding out core software systems. |
| **Engineering & Applied Technology** | 0.1000 | **0.1000** | Retain 10%. Supported by Digital Principles, Computer Architecture, and Embedded Systems electives. |
| **Science & Research** | 0.1000 | **0.0500** | Basic science was reduced in the 2021 regulations relative to 2018 (which had 10 credits of Physics/Chemistry). 5% accurately reflects discrete scientific inquiry. |
| **Creative & Design** | 0.0000 | **0.0500** | Replaces unjustified zero. Direct curriculum support: `213CSE3318 User Interface Design` (4 credits), `213CSE3102 Augmented Reality`, and 16 credits of Design Projects. |
| **Communication & Media** | 0.0000 | **0.0500** | Replaces unjustified zero. ABET Outcome 3, KARE PO10, and mandatory non-credit Soft Skills & English proficiency (Table 9, BEC/TOEFL benchmark). |
| **Business & Entrepreneurship** | 0.0000 | **0.0500** | Replaces unjustified zero. Explicitly embedded in KARE Foundation Core ("Entrepreneurship and Innovation") and PEO3 ("operate as an entrepreneur"). |
| **Social & Human Services** | 0.0000 | **0.0250** | Replaces unjustified zero. Mandatory `216CSE3201 Community Service Project` (3 credits) and societal engineering solutions (PO6, PO7). |
| **Law, Public Policy & Society** | 0.0000 | **0.0250** | Replaces unjustified zero. `213CSE4307 Digital Forensics`, cyber ethics, and mandatory Indian Constitution. |
| **Practical, Skilled & Applied Work** | 0.0000 | **0.0000** | Retained at 0.0000. Differentiates academic engineering from vocational technician trades. |
| **Finance & Economics** | 0.0000 | **0.0000** | Retained at 0.0000. No core finance coursework in baseline degree. |
| **Health & Life Sciences** | 0.0000 | **0.0000** | Retained at 0.0000. Biology for Engineers was removed as mandatory core in 2021. |
| **TOTAL** | **1.0000** | **1.0000** | Both distributions strictly conform to $\sum = 1.0000$. |

---

### 2.2 Aptitude Dimensions (5 Dimensions, $\sum = 1.0000$)

| Dimension | Existing Weight | Proposed Weight | Evidence-Based Justification |
|---|---|---|---|
| **Logical** | 0.4000 | **0.3500** | Foundational logic in Discrete Mathematics (`212CSE2101`) and Automata/Compiler Design (`212CSE3304`). Remains primary aptitude. |
| **Analytical** | 0.2500 | **0.2500** | Retain 25%. Supported by Design and Analysis of Algorithms (`212CSE3301`) and Data Structures (`212CSE2301`). |
| **Pattern** | 0.2000 | **0.1500** | Slightly reduced from 20% to 15% to avoid construct overlap with analytical decomposition and provide headroom for numerical math. |
| **Numerical** | 0.1000 | **0.1500** | Increased from 10% to 15%. Directly supported by the mandatory 15-credit university mathematics requirement (Discrete Math, Calculus, Linear Algebra, Probability & Statistics). |
| **Verbal** | 0.0500 | **0.1000** | Increased from 5% to 10%. Reflects the technical specification comprehension, documentation writing, and mandatory English language proficiency benchmarks. |
| **TOTAL** | **1.0000** | **1.0000** | Both distributions strictly conform to $\sum = 1.0000$. |

---

### 2.3 RIASEC Dimensions (6 Dimensions, $\sum = 1.0000$)

| Dimension | Existing Weight | Proposed Weight | Evidence-Based Justification |
|---|---|---|---|
| **Investigative (I)** | 0.5000 | **0.4500** | Primary cognitive orientation for computational inquiry, algorithm design, and machine learning research. |
| **Conventional (C)** | 0.2000 | **0.2000** | Retain 20%. Supported by Software Testing, formal syntax conformity, and structured verification. |
| **Realistic (R)** | 0.1500 | **0.1500** | Retain 15%. Supported by computer architecture labs, network hardware, and embedded systems. |
| **Enterprising (E)** | 0.1000 | **0.1000** | Retain 10%. Supported by agile team leadership, project coordination, and entrepreneurship core. |
| **Artistic (A)** | 0.0500 | **0.0500** | Retain 5%. Supported by UI/UX design, augmented reality, and creative software design. |
| **Social (S)** | 0.0000 | **0.0500** | Replaces unjustified zero. Supported by mandatory 3-credit Community Service Project, team capstone projects, and ABET Outcome 5. |
| **TOTAL** | **1.0000** | **1.0000** | Both distributions strictly conform to $\sum = 1.0000$. |

---

### 2.4 Situational Dimensions (4 Dimensions, $\sum = 1.0000$)

| Dimension | Existing Weight | Proposed Weight | Evidence-Based Justification |
|---|---|---|---|
| **Analytical Decision-Making** | 0.6000 | **0.5000** | Dominant situational task in algorithm and architectural selection, but 60% over-indexes on analysis at the expense of societal context. |
| **Trade-off & Prioritization** | 0.2000 | **0.2000** | Retain 20%. Supported by engineering trade-offs in systems, networks, and databases. |
| **Practical Action Orientation** | 0.1500 | **0.2000** | Increased from 15% to 20%. Directly supported by the fact that 10 out of 14 core courses feature integrated hands-on practical lab sessions. |
| **Stakeholder Awareness** | 0.0500 | **0.1000** | Increased from 5% to 10%. Directly supported by mandatory community service project, societal engineering impact (PO6, PO7), and professional ethics (PO8). |
| **TOTAL** | **1.0000** | **1.0000** | Both distributions strictly conform to $\sum = 1.0000$. |

---

### 2.5 Study Preferences (5 Opposing Pairs, Each $\sum = 1.0000$)

*Recommendation: Retain existing baseline weights.* The university evidence strongly substantiates the existing 5 study pairs:
1. **Structured (0.6) vs. Flexible (0.4)**: Corresponds to continuous assessment (35% sessional exams vs. open-ended project tasks).
2. **Theory (0.5) vs. Application (0.5)**: Corresponds directly to KARE Integrated Course (IC-T) structure balancing lecture and lab hours.
3. **Independent (0.6) vs. Collaborative (0.4)**: Corresponds to individual sessional accountability (60%) vs. team capstone design (40%).
4. **Deep Exploration (0.7) vs. Efficient Completion (0.3)**: Corresponds to complex debugging, compiler design, and 30 hr/wk capstone demands.
5. **Planned (0.4) vs. Adaptive Response (0.6)**: Corresponds to Agile methodology (`213CSE3319`) and iterative debugging.

---

## 3. Human SME Review Questions

1. **On Proposed Interest Baseline Reallocation**: Does reallocating 5% to Creative & Design and 5% to Communication accurately reflect the department's emphasis on UI/UX, Design Projects, and English communication benchmarks?
2. **On Numerical Aptitude (15%)**: Is a 15% weight for Numerical aptitude sufficient, or does the 15-credit mathematics load warrant an even higher weighting (e.g., 20%)?
3. **On Social RIASEC (5%)**: Does the department endorse adding a 5% Social weight to reflect the mandatory Community Service Project (`216CSE3201`) and collaborative capstone projects?

---

## 4. Next Step in Governance
These proposed weights will be submitted to the academic administrator and domain reviewers. Only upon explicit human approval will a formal review request (`POST /api/admin/course-profiles/1/review`) be prepared.
