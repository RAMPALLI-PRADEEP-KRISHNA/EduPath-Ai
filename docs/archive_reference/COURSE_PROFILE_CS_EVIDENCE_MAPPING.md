# Evidence Mapping Matrix — CourseProfile ID 1 (Computer Science, Version 1.0)

---

## 1. Executive Summary

This document establishes an authoritative evidence-mapping review matrix for **Computer Science CourseProfile ID 1 (Version 1.0)**. The purpose of this matrix is to cross-examine each configured weight against recognized academic standards, curriculum models, and accreditation criteria.

### Scope & Invariants
- **Profile Inspected**: Computer Science (`course_id = 1`, `version = '1.0'`).
- **Current Status**: `REVIEW`.
- **Governing Policy**: Read-only mapping and research documentation. No CourseProfile weights are altered, no review decision is recorded, and no activation is performed.
- **Evidence Baseline**: Cross-referenced against the joint ACM/IEEE-CS/AAAI Computer Science Curricula 2023 (CS2023) and the ABET Criteria for Accrediting Computing Programs (2026–2027).

---

## 2. Source Register

The authoritative references utilized in this evidence mapping are:

| Source Code | Source Title | Publishing Organization | Canonical URL / Document ID | Relevant Section / Scope |
|---|---|---|---|---|
| **SRC-ACM-CS2023** | Computer Science Curricula 2023 (CS2023) | ACM, IEEE-CS, AAAI Joint Task Force | [https://csed.acm.org/wp-content/uploads/2025/11/CS2023-Report.htm](https://csed.acm.org/wp-content/uploads/2025/11/CS2023-Report.htm) | Section 2 (Knowledge Model, Core/KA Hours), Section 3 (17 Knowledge Areas: AL, SDF, FPL, SE, AR, OS, SF, PDC, DM, AI, MSF, SEP), Competency Framework |
| **SRC-ABET-CAC** | Criteria for Accrediting Computing Programs, 2026–2027 | Computing Accreditation Commission (CAC) of ABET | [https://www.abet.org/accreditation/accreditation-criteria/criteria-for-accrediting-computing-programs-2026-2027/](https://www.abet.org/accreditation/accreditation-criteria/criteria-for-accrediting-computing-programs-2026-2027/) | Part I General Criteria (Criterion 3: Student Outcomes 1–5; Criterion 5: Curriculum); Part IV Program Criteria: Computer Science (Outcome 6, Curriculum Criteria a, b, c) |
| **SRC-UNI-SYLLABUS** | Institutional University Syllabus & Degree Catalog | Target University / Department of Computer Science | *Not Available in Repository* | Official curriculum course outlines, semester credit allocations, assessment breakdown, laboratory guidelines |

---

## 3. Existing Configured Weight Matrix (Preserved Exactly)

The weights configured in [`V11__seed_pilot_course_profiles.sql`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/EduPath-Ai-main/backend/src/main/resources/db/migration/V11__seed_pilot_course_profiles.sql#L7-L16) and preserved without normalization:

| Category | Dimension / Pair | Configured Weight | Mathematical Constraint |
|---|---|---|---|
| **Interest (12)** | Technology & Computing | 0.5000 | $\sum = 1.0000$ |
| | Data & Analytics | 0.3000 | |
| | Engineering & Applied Technology | 0.1000 | |
| | Science & Research | 0.1000 | |
| | Health & Life Sciences | 0.0000 | |
| | Business & Entrepreneurship | 0.0000 | |
| | Finance & Economics | 0.0000 | |
| | Creative & Design | 0.0000 | |
| | Communication & Media | 0.0000 | |
| | Social & Human Services | 0.0000 | |
| | Law, Public Policy & Society | 0.0000 | |
| | Practical, Skilled & Applied Work | 0.0000 | |
| **Aptitude (5)** | Logical | 0.4000 | $\sum = 1.0000$ |
| | Analytical | 0.2500 | |
| | Pattern | 0.2000 | |
| | Numerical | 0.1000 | |
| | Verbal | 0.0500 | |
| **RIASEC (6)** | Investigative (I) | 0.5000 | $\sum = 1.0000$ |
| | Conventional (C) | 0.2000 | |
| | Realistic (R) | 0.1500 | |
| | Enterprising (E) | 0.1000 | |
| | Artistic (A) | 0.0500 | |
| | Social (S) | 0.0000 | |
| **Situational (4)** | Analytical Decision-Making | 0.6000 | $\sum = 1.0000$ |
| | Trade-off & Prioritization | 0.2000 | |
| | Practical Action Orientation | 0.1500 | |
| | Stakeholder Awareness | 0.0500 | |
| **Study Pairs (5)** | Structured / Flexible | 0.6000 / 0.4000 | Pair $\sum = 1.0000$ |
| | Theory / Application | 0.5000 / 0.5000 | Pair $\sum = 1.0000$ |
| | Independent / Collaborative | 0.6000 / 0.4000 | Pair $\sum = 1.0000$ |
| | Deep Exploration / Efficient Completion | 0.7000 / 0.3000 | Pair $\sum = 1.0000$ |
| | Planned / Adaptive Response | 0.4000 / 0.6000 | Pair $\sum = 1.0000$ |

---

## 4. Complete Evidence Mapping Matrix

### 4.1 Interest Dimensions (12 Dimensions)

#### 1. Technology & Computing (Weight: 0.5000)
- **Curriculum Evidence**: SRC-ACM-CS2023 mandates foundational core knowledge areas including Software Development Fundamentals (SDF), Architecture & Organization (AR), Operating Systems (OS), Systems Fundamentals (SF), and Software Engineering (SE). SRC-ABET-CAC CS Program Criterion 5(a) requires at least 40 semester credit hours of computing.
- **Learning Outcome**: ABET CS Outcome 6: "Apply computer science theory and software development fundamentals to produce computing-based solutions."
- **Source Reference**: SRC-ACM-CS2023 (Section 2 & 3: SDF, SE, SF); SRC-ABET-CAC (CS Program Criterion 3 & 5a).
- **Strength of Evidence**: **STRONG**.
- **Missing Information**: Program-specific elective credit ratio vs. core computing credit ratio.
- **Reviewer Question**: Does 50% accurately represent the primary technical curriculum core across the university’s program?
- **Recommendation**: **RETAIN**.

#### 2. Data & Analytics (Weight: 0.3000)
- **Curriculum Evidence**: SRC-ACM-CS2023 dedicates the Data Management (DM) and Artificial Intelligence (AI) knowledge areas. Algorithmic Foundations (AL) covers searching, sorting, and data representation. SRC-ABET-CAC CS Criterion 5(a)(iii) requires exposure to information management.
- **Learning Outcome**: ABET Criterion 3 Outcome 1: "Analyze a complex computing problem and apply principles of computing and other relevant disciplines to identify solutions."
- **Source Reference**: SRC-ACM-CS2023 (AL, DM, AI Knowledge Areas); SRC-ABET-CAC (Criterion 5a).
- **Strength of Evidence**: **MODERATE**.
- **Missing Information**: Syllabus distinction between standard CS and specialized Data Science / Machine Learning tracks.
- **Reviewer Question**: Does 30% over-index on data analytics relative to core systems and software engineering for general CS?
- **Recommendation**: **RETAIN** (Subject to SME review).

#### 3. Engineering & Applied Technology (Weight: 0.1000)
- **Curriculum Evidence**: SRC-ACM-CS2023 Architecture & Organization (AR) and Systems Fundamentals (SF) cover hardware, digital logic, and embedded controllers. SRC-ABET-CAC Criterion 5(a)(iii) mandates computer architecture and organization.
- **Learning Outcome**: Ability to evaluate hardware-software interfaces and system execution platforms.
- **Source Reference**: SRC-ACM-CS2023 (AR, SF); SRC-ABET-CAC (CS Criterion 5a).
- **Strength of Evidence**: **MODERATE**.
- **Missing Information**: Specific hardware laboratory requirements in the target university syllabus.
- **Reviewer Question**: Is 10% sufficient for applied systems engineering, or do lab courses require higher weight?
- **Recommendation**: **RETAIN**.

#### 4. Science & Research (Weight: 0.1000)
- **Curriculum Evidence**: SRC-ABET-CAC CS Criterion 5(c) explicitly requires "Coursework that develops and applies the scientific method in a non-computing area" and 15 credit hours of math/statistics (Criterion 5b). SRC-ACM-CS2023 includes Algorithmic Foundations (AL) and Mathematical & Statistical Foundations (MSF).
- **Learning Outcome**: Systematic experimentation, empirical benchmarking, and scientific modeling.
- **Source Reference**: SRC-ABET-CAC (CS Criterion 5b, 5c); SRC-ACM-CS2023 (AL, MSF).
- **Strength of Evidence**: **MODERATE**.
- **Missing Information**: Number of mandatory natural science laboratory courses in the specific university curriculum.
- **Reviewer Question**: Does 10% appropriately capture foundational discrete science and non-computing laboratory requirements?
- **Recommendation**: **RETAIN**.

#### 5. Health & Life Sciences (Weight: 0.0000)
- **Curriculum Evidence**: Neither SRC-ACM-CS2023 CS Core nor SRC-ABET-CAC mandates life sciences; bioinformatics and medical computing exist only as interdisciplinary electives.
- **Learning Outcome**: None required in standard CS core.
- **Source Reference**: SRC-ACM-CS2023 (Section 2 Core Hours); SRC-ABET-CAC.
- **Strength of Evidence**: **STRONG**.
- **Missing Information**: Existence of specialized biomedical computing tracks.
- **Reviewer Question**: Confirm whether the baseline degree requires zero biomedical modules.
- **Recommendation**: **RETAIN**.

#### 6. Business & Entrepreneurship (Weight: 0.0000)
- **Curriculum Evidence**: SRC-ACM-CS2023 notes project management in Software Engineering (SE), but business administration is non-core. SRC-ABET-CAC has no business coursework mandate.
- **Learning Outcome**: Professional responsibilities are covered under ethics (SEP), not business venture operation.
- **Source Reference**: SRC-ACM-CS2023 (SE, SEP).
- **Strength of Evidence**: **MODERATE**.
- **Missing Information**: Whether tech entrepreneurship is an elective or mandatory capstone component.
- **Reviewer Question**: Should tech venture creation or agile management assign a baseline weight > 0?
- **Recommendation**: **RETAIN** (Baseline heuristic 0.0 is justified).

#### 7. Finance & Economics (Weight: 0.0000)
- **Curriculum Evidence**: Computational finance is absent from CS core in SRC-ACM-CS2023 and SRC-ABET-CAC.
- **Learning Outcome**: None in core curriculum.
- **Source Reference**: SRC-ACM-CS2023.
- **Strength of Evidence**: **STRONG**.
- **Missing Information**: None for baseline CS.
- **Reviewer Question**: Confirm finance is strictly elective.
- **Recommendation**: **RETAIN**.

#### 8. Creative & Design (Weight: 0.0000)
- **Curriculum Evidence**: SRC-ACM-CS2023 includes Human-Computer Interaction (HCI) and Graphics & Interactive Techniques (GIT). However, CS Core hours for GIT are minimal (KA Core/Elective).
- **Learning Outcome**: ABET Criterion 3 Outcome 2: "Design, implement, and evaluate a computing-based solution to meet a given set of computing requirements..."
- **Source Reference**: SRC-ACM-CS2023 (HCI, GIT); SRC-ABET-CAC (Outcome 2).
- **Strength of Evidence**: **WEAK**.
- **Missing Information**: Degree to which user experience (UX) and interface design are taught in the mandatory curriculum.
- **Reviewer Question**: Does assigning 0.0000 unfairly penalize students oriented toward UI/UX and creative software design?
- **Recommendation**: **RECONSIDER** (Reviewer to evaluate if 0.05 or 0.0 is warranted).

#### 9. Communication & Media (Weight: 0.0000)
- **Curriculum Evidence**: SRC-ABET-CAC General Criterion 3 Outcome 3 explicitly mandates "Communicate effectively in a variety of professional contexts." SRC-ACM-CS2023 SEP highlights communication dispositions.
- **Learning Outcome**: Effective oral, written, and technical documentation.
- **Source Reference**: SRC-ABET-CAC (Criterion 3 Outcome 3); SRC-ACM-CS2023 (SEP).
- **Strength of Evidence**: **WEAK** (Conflict between curriculum outcome and 0.0000 interest weight).
- **Missing Information**: Whether communication is treated as a general education requirement or embedded technical communication.
- **Reviewer Question**: Does a student entering CS need baseline interest in technical communication, or is technical competence the sole gating factor?
- **Recommendation**: **RECONSIDER** (Evaluate whether 0.0000 reflects discipline interest vs. communication outcome).

#### 10. Social & Human Services (Weight: 0.0000)
- **Curriculum Evidence**: While computing for social good is an application area in CS2023, direct human services (social work, counseling) are outside CS.
- **Learning Outcome**: None required in core technical outcomes.
- **Source Reference**: SRC-ACM-CS2023.
- **Strength of Evidence**: **STRONG**.
- **Missing Information**: None.
- **Reviewer Question**: Confirm no direct social service coursework is mandatory.
- **Recommendation**: **RETAIN**.

#### 11. Law, Public Policy & Society (Weight: 0.0000)
- **Curriculum Evidence**: SRC-ABET-CAC Criterion 3 Outcome 4 requires students to "recognize professional responsibilities and make informed judgments in computing practice based on legal and ethical principles." SRC-ACM-CS2023 includes Society, Ethics, and the Profession (SEP).
- **Learning Outcome**: Legal, privacy, intellectual property, and ethical compliance in computing.
- **Source Reference**: SRC-ABET-CAC (Outcome 4); SRC-ACM-CS2023 (SEP).
- **Strength of Evidence**: **WEAK** (Outcome is mandatory, but interest weight is 0.0).
- **Missing Information**: Credit allocation for standalone cyberlaw/ethics courses.
- **Reviewer Question**: Does 0.0000 properly reflect student vocational interest while ethical awareness is handled through situational scoring?
- **Recommendation**: **RETAIN** (If legal/ethical aspects are captured under Situational/Ethics).

#### 12. Practical, Skilled & Applied Work (Weight: 0.0000)
- **Curriculum Evidence**: CS curricula differentiate academic software engineering and systems architecture from trade/technician vocational work.
- **Learning Outcome**: Academic analysis and algorithmic design rather than technician maintenance.
- **Source Reference**: SRC-ACM-CS2023; SRC-ABET-CAC.
- **Strength of Evidence**: **STRONG**.
- **Missing Information**: None.
- **Reviewer Question**: Confirm differentiation from IT technician programs.
- **Recommendation**: **RETAIN**.

---

### 4.2 Aptitude Dimensions (5 Dimensions)

#### 1. Logical (Weight: 0.4000)
- **Curriculum Evidence**: SRC-ACM-CS2023 Algorithmic Foundations (AL) and Mathematical & Statistical Foundations (MSF) emphasize propositional logic, predicate calculus, algorithmic complexity, and formal automata theory. SRC-ABET-CAC Criterion 5(b) requires discrete mathematics.
- **Learning Outcome**: ABET Criterion 3 Outcome 1 & CS Outcome 6: Applying formal logic to computational design.
- **Source Reference**: SRC-ACM-CS2023 (AL, MSF); SRC-ABET-CAC (CS Criterion 5b).
- **Strength of Evidence**: **STRONG**.
- **Missing Information**: Cognitive validation tests correlating formal logic aptitude scores with early CS persistence.
- **Reviewer Question**: Is 40% the correct relative weight compared to analytical and pattern recognition?
- **Recommendation**: **RETAIN**.

#### 2. Analytical (Weight: 0.2500)
- **Curriculum Evidence**: Algorithm analysis (asymptotic notation, recurrence relations) in CS2023 AL; calculus and probability in ABET Criterion 5(b).
- **Learning Outcome**: ABET Outcome 1: "Analyze a complex computing problem..."
- **Source Reference**: SRC-ACM-CS2023 (AL); SRC-ABET-CAC (Outcome 1).
- **Strength of Evidence**: **STRONG**.
- **Missing Information**: Construct overlap between 'Logical' and 'Analytical' in the assessment psychometrics.
- **Reviewer Question**: Does the combined 65% (40% Logical + 25% Analytical) adequately separate logical derivation from mathematical decomposition?
- **Recommendation**: **RETAIN**.

#### 3. Pattern (Weight: 0.2000)
- **Curriculum Evidence**: Abstract syntax tree recognition, recurring architectural patterns, regular expressions, algorithmic paradigms (dynamic programming, divide-and-conquer).
- **Learning Outcome**: Software structural design and data abstraction (CS2023 SDF, FPL).
- **Source Reference**: SRC-ACM-CS2023 (SDF, FPL).
- **Strength of Evidence**: **MODERATE**.
- **Missing Information**: Psychometric definition of the "Pattern" aptitude assessment questions.
- **Reviewer Question**: Does pattern recognition test spatial patterns, syntactic patterns, or algorithmic patterns?
- **Recommendation**: **RETAIN**.

#### 4. Numerical (Weight: 0.1000)
- **Curriculum Evidence**: SRC-ABET-CAC Criterion 5(b) requires mathematics "at least equivalent to introductory calculus", discrete math, and probability/statistics. CS2023 MSF requires calculus and linear algebra for graphics and machine learning.
- **Learning Outcome**: Numerical precision, matrix transformations, statistical analysis of algorithms.
- **Source Reference**: SRC-ABET-CAC (Criterion 5b); SRC-ACM-CS2023 (MSF).
- **Strength of Evidence**: **MODERATE**.
- **Missing Information**: Target institution’s calculus prerequisites (single-variable vs. multivariable calculus).
- **Reviewer Question**: Is 10% Numerical under-weighted given calculus, linear algebra, and discrete math requirements?
- **Recommendation**: **RETAIN** (Reviewer to examine if math load warrants higher numerical weighting).

#### 5. Verbal (Weight: 0.0500)
- **Curriculum Evidence**: Reading technical specifications, API documentation, and code comprehension. ABET Criterion 3 Outcome 3 requires effective communication.
- **Learning Outcome**: Professional reading comprehension and specification translation.
- **Source Reference**: SRC-ABET-CAC (Criterion 3 Outcome 3).
- **Strength of Evidence**: **WEAK**.
- **Missing Information**: Evidence demonstrating whether low verbal aptitude impedes software engineering specification understanding.
- **Reviewer Question**: Does 5% understate the language proficiency required to parse complex problem statements and system requirements?
- **Recommendation**: **RECONSIDER** (Reviewer to verify minimum verbal threshold).

---

### 4.3 RIASEC Dimensions (6 Dimensions)

*Strict Evidence Rule Note: Curriculum guidelines specify subject content, not Holland RIASEC occupational personality distributions. Holland occupational distributions are derived from vocational psychology (e.g., O\*NET / ACT). Curriculum standards cannot independently validate RIASEC weightings.*

#### 1. Investigative (I) (Weight: 0.5000)
- **Curriculum Evidence**: High alignment with problem solving, algorithmic experimentation, mathematical deduction, and analytical research (CS2023 AL, SF).
- **Learning Outcome**: Inquiry-based discovery and computational problem decomposition.
- **Source Reference**: SRC-ACM-CS2023 (Algorithmic Foundations & Scientific Method).
- **Strength of Evidence**: **MODERATE** (High logical affinity, but Holland construct is psychological).
- **Missing Information**: Empirical correlation study between student Investigative interest and CS graduation rate.
- **Reviewer Question**: Does academic CS align primarily with Investigative (50%) over Conventional (20%)?
- **Recommendation**: **RETAIN**.

#### 2. Conventional (C) (Weight: 0.2000)
- **Curriculum Evidence**: High requirement for syntactic rigor, formal grammars, unit testing standards, configuration management, and rule-following (CS2023 SDF, FPL).
- **Learning Outcome**: Disciplined software development processes, verification, and code syntax compliance.
- **Source Reference**: SRC-ACM-CS2023 (SDF, SE).
- **Strength of Evidence**: **MODERATE**.
- **Missing Information**: Evaluation of whether software development is more Conventional than Realistic.
- **Reviewer Question**: Does 20% Conventional capture the structured, detail-oriented compliance required in programming?
- **Recommendation**: **RETAIN**.

#### 3. Realistic (R) (Weight: 0.1500)
- **Curriculum Evidence**: Systems programming, computer architecture labs, physical networking, server configuration (CS2023 AR, OS, NC).
- **Learning Outcome**: Interacting with hardware, physical networks, and systems equipment.
- **Source Reference**: SRC-ACM-CS2023 (AR, OS).
- **Strength of Evidence**: **MODERATE**.
- **Missing Information**: Laboratory equipment exposure in standard lecture-based CS degrees.
- **Reviewer Question**: Does 15% Realistic over-state physical/mechanical engagement for pure software majors?
- **Recommendation**: **RETAIN**.

#### 4. Enterprising (E) (Weight: 0.1000)
- **Curriculum Evidence**: Project leadership, team coordination, agile standups, and stakeholder presentations (CS2023 SE, SEP).
- **Learning Outcome**: ABET Criterion 3 Outcome 5: "Function effectively as a member or leader of a team..."
- **Source Reference**: SRC-ABET-CAC (Outcome 5); SRC-ACM-CS2023 (SE).
- **Strength of Evidence**: **WEAK**.
- **Missing Information**: Curricular evidence distinguishing team leadership from business enterprise.
- **Reviewer Question**: Is 10% Enterprising appropriate for general CS?
- **Recommendation**: **RETAIN**.

#### 5. Artistic (A) (Weight: 0.0500)
- **Curriculum Evidence**: Novel algorithmic thinking, user interface design, creative game development, expressive software construction.
- **Learning Outcome**: Innovative solution design (ABET Outcome 2).
- **Source Reference**: SRC-ACM-CS2023 (GIT, HCI).
- **Strength of Evidence**: **WEAK**.
- **Missing Information**: Creative arts coursework integration in CS.
- **Reviewer Question**: Is 5% Artistic justified or merely a non-zero placeholder?
- **Recommendation**: **RETAIN**.

#### 6. Social (S) (Weight: 0.0000)
- **Curriculum Evidence**: ABET Criterion 3 Outcome 5 requires teamwork, and Outcome 3 requires communication. However, direct human-service delivery (counseling, healthcare, social support) is absent.
- **Learning Outcome**: Team collaboration (interpersonal, but not social assistance).
- **Source Reference**: SRC-ABET-CAC (Criterion 3 Outcome 5).
- **Strength of Evidence**: **WEAK** (Teamwork is mandated, yet Social weight is 0.0000).
- **Missing Information**: Vocational psychology data clarifying whether collaborative software engineering maps to Holland 'S' or Holland 'E'.
- **Reviewer Question**: Does a 0.0000 Social weight discourage collaborative team-oriented students from selecting CS?
- **Recommendation**: **INSUFFICIENT EVIDENCE** (Requires vocational psychologist / SME evaluation).

---

### 4.4 Situational Dimensions (4 Dimensions)

#### 1. Analytical Decision-Making (Weight: 0.6000)
- **Curriculum Evidence**: Continuous requirement to select algorithms, evaluate big-O time/space complexity, benchmark software, and perform root-cause debugging (CS2023 AL, SF).
- **Learning Outcome**: ABET Criterion 3 Outcome 1: "Analyze a complex computing problem and apply principles of computing... to identify solutions."
- **Source Reference**: SRC-ABET-CAC (Outcome 1); SRC-ACM-CS2023 (AL).
- **Strength of Evidence**: **STRONG**.
- **Missing Information**: Program-specific grading rubrics for analytical project choices.
- **Reviewer Question**: Is 60% justified as the dominant situational decision-making attribute?
- **Recommendation**: **RETAIN**.

#### 2. Trade-off & Prioritization (Weight: 0.2000)
- **Curriculum Evidence**: Engineering trade-offs between execution speed, memory footprint, security constraints, and development deadlines (CS2023 SE, SEC, SF).
- **Learning Outcome**: ABET Criterion 3 Outcome 2: Evaluating solutions to meet given computing requirements.
- **Source Reference**: SRC-ABET-CAC (Outcome 2); SRC-ACM-CS2023 (SE, SEC).
- **Strength of Evidence**: **MODERATE**.
- **Missing Information**: Upper-division software engineering case study rubrics.
- **Reviewer Question**: Does 20% accurately reflect engineering trade-offs encountered in systems programming?
- **Recommendation**: **RETAIN**.

#### 3. Practical Action Orientation (Weight: 0.1500)
- **Curriculum Evidence**: Hands-on programming assignments, code deliverables, debugging lab sessions, capstone implementations.
- **Learning Outcome**: ABET CS Program Criterion 5(a)(v): "A major project that requires integration and application of knowledge..."
- **Source Reference**: SRC-ABET-CAC (CS Criterion 5a).
- **Strength of Evidence**: **MODERATE**.
- **Missing Information**: Percentage of degree credits tied directly to programming laboratories.
- **Reviewer Question**: Does 15% provide sufficient balance against theoretical analytical decisions?
- **Recommendation**: **RETAIN**.

#### 4. Stakeholder Awareness (Weight: 0.0500)
- **Curriculum Evidence**: ABET Criterion 3 Outcome 4 requires recognizing computing impacts on individuals, organizations, and society. CS2023 SEP mandates understanding accessibility and diverse user needs.
- **Learning Outcome**: ABET Outcome 4: Informed judgments based on legal and ethical principles; understanding societal impact.
- **Source Reference**: SRC-ABET-CAC (Outcome 4); SRC-ACM-CS2023 (SEP).
- **Strength of Evidence**: **WEAK** (Outcome is heavily emphasized in ABET, yet weight is only 5%).
- **Missing Information**: Client-sponsored project requirements in the institution's capstone sequence.
- **Reviewer Question**: Does 5% under-represent modern user-centric, accessible, and ethical computing standards?
- **Recommendation**: **RECONSIDER** (Reviewer to determine if modern ethical software engineering requires 0.10+).

---

### 4.5 Study Preferences (5 Opposing Pairs)

#### Pair 1: Structured (0.6000) vs. Flexible (0.4000)
- **Curriculum Evidence**: CS courses feature formal syntax, strict grading test harnesses, and automated autograders (Structured), while open-ended software design projects require adaptability (Flexible).
- **Learning Outcome**: Conformance to rigorous software specifications alongside adaptive problem-solving.
- **Source Reference**: SRC-ACM-CS2023 (SDF, SE).
- **Strength of Evidence**: **MODERATE**.
- **Missing Information**: Departmental assessment breakdown (autograded assignments vs. open-ended project work).
- **Reviewer Question**: Does 60% Structured accurately mirror syllabus assignment structures?
- **Recommendation**: **RETAIN**.

#### Pair 2: Theory (0.5000) vs. Application (0.5000)
- **Curriculum Evidence**: ABET CS Program Criterion 5 mandates substantial coverage of theory, algorithms, and mathematics (Theory) AND general-purpose programming, system implementation, and a major project (Application).
- **Learning Outcome**: ABET CS Outcome 6: "Apply computer science theory and software development fundamentals to produce computing-based solutions."
- **Source Reference**: SRC-ABET-CAC (CS Criterion 3 Outcome 6 & Criterion 5a).
- **Strength of Evidence**: **STRONG**.
- **Missing Information**: Exact lecture vs. laboratory credit ratio in the target university syllabus.
- **Reviewer Question**: Is a 50/50 balance between theoretical mathematical rigor and practical software engineering representative?
- **Recommendation**: **RETAIN**.

#### Pair 3: Independent (0.6000) vs. Collaborative (0.4000)
- **Curriculum Evidence**: ABET Criterion 3 Outcome 5 requires functioning effectively in teams (Collaborative), while foundational programming homework, exams, and algorithmic problem sets are completed individually under academic integrity rules (Independent).
- **Learning Outcome**: Individual mastery of algorithms alongside collaborative software engineering capstone participation.
- **Source Reference**: SRC-ABET-CAC (Criterion 3 Outcome 5); SRC-ACM-CS2023 (SE).
- **Strength of Evidence**: **MODERATE**.
- **Missing Information**: Proportion of course grades determined by group projects vs. individual examinations.
- **Reviewer Question**: Does 60% Independent / 40% Collaborative accurately reflect typical CS coursework grading policies?
- **Recommendation**: **RETAIN**.

#### Pair 4: Deep Exploration (0.7000) vs. Efficient Completion (0.3000)
- **Curriculum Evidence**: Debugging complex software bugs, optimizing algorithmic complexity, and understanding memory architectures require sustained focus and deep inquiry (Deep Exploration).
- **Learning Outcome**: Rigorous troubleshooting and in-depth algorithmic analysis (CS2023 AL, SF).
- **Source Reference**: SRC-ACM-CS2023 (AL, Professional Dispositions: Persistence).
- **Strength of Evidence**: **MODERATE**.
- **Missing Information**: Empirical workload and project duration metrics from actual courses.
- **Reviewer Question**: Does 70% Deep Exploration match student cognitive demands during programming and debugging?
- **Recommendation**: **RETAIN**.

#### Pair 5: Planned (0.4000) vs. Adaptive Response (0.6000)
- **Curriculum Evidence**: Upfront software architecture design and formal specifications (Planned) must be balanced with iterative test-driven development, runtime debugging, and refactoring (Adaptive Response).
- **Learning Outcome**: Iterative software implementation and test-driven adaptation (CS2023 SDF, SE).
- **Source Reference**: SRC-ACM-CS2023 (SE, SDF).
- **Strength of Evidence**: **MODERATE**.
- **Missing Information**: Agile methodology vs. waterfall methodology curriculum coverage in software engineering courses.
- **Reviewer Question**: Does modern programming practice require more Adaptive Response (60%) than Upfront Planning (40%)?
- **Recommendation**: **RETAIN**.

---

## 5. Unsupported Assumptions Identified

1. **Curriculum Hours as Proxy for Student Interest**: The heuristic model assumes that because a curriculum dedicates 50% of its credits to computing, a student must possess a 0.50 interest score in Technology. In educational psychology, curriculum coverage does not automatically translate to a student's vocational interest profile.
2. **RIASEC Zero-Weight Assumption for Social**: The model sets Holland Social to `0.0000`, assuming CS involves zero social engagement. However, ABET mandates teamwork (Outcome 5) and stakeholder communication (Outcome 3), which require strong interpersonal orientation.
3. **Equating Learning Outcomes with Natural Aptitudes**: ABET outcomes specify what a graduate should be able to *do*, not what innate cognitive aptitudes an applicant must possess prior to instruction.
4. **Pedagogical Assessment Styles Imposed as Student Study Preferences**: Study pair weights reflect typical instructional formats (e.g., individual autograders), not necessarily the exclusive learning style a student must exhibit to succeed.

---

## 6. Missing Evidence & Document Registry Requirements

### Missing University-Specific Documentation
Because no institutional syllabus was discovered in the repository, the following official documents must be obtained from the target academic institution before final approval:
1. **Departmental Syllabus & Course Outlines**: Comprehensive syllabi for CS Core courses (Data Structures, Algorithms, Computer Architecture, Operating Systems, Software Engineering, Capstone Project).
2. **Curriculum Credit Allocation Sheet**: Formal breakdown of lecture, lab, and tutorial credit hours across the 8 semesters.
3. **Institutional Program Learning Outcomes (PLOs) & Course Learning Outcomes (CLOs)**: Official mappings published by the university curriculum committee.
4. **Grading & Assessment Rubrics**: Course evaluation policies indicating the exact percentage split between individual exams, autograded homework, and team capstone projects.
5. **Local Accreditation / Statutory Approval**: National or regional accreditation filings confirming curriculum standards.

---

## 7. Recommended Questions for Computer Science Subject-Matter Expert (SME)

1. **On Data & Analytics Weight (0.3000)**: Does a 30% weight in Data & Analytics accurately reflect your core Bachelor's in CS, or does it over-represent data science electives at the expense of systems and software engineering?
2. **On Creative & Design (0.0000)**: In your department, do HCI, UI/UX, and front-end software design courses justify a baseline weight of 0.05 rather than 0.0000?
3. **On Verbal Aptitude (0.0500)**: Given the cognitive load of reading complex technical specifications, APIs, and academic papers, is 5% Verbal aptitude too low?
4. **On Social Orientation (0.0000)**: Does setting Social to 0.0000 risk discouraging highly collaborative, team-oriented applicants who thrive in agile team environments?
5. **On Stakeholder Awareness (0.0500)**: In light of ABET Criterion 3 Outcome 4 (ethical, legal, and societal impact), should Stakeholder Awareness be weighted higher (e.g., 0.1000)?
6. **On Study Pair 2 (Theory 0.5000 / Application 0.5000)**: What is the exact credit-hour balance between formal theoretical lectures and hands-on laboratory programming in your degree?

---

## 8. Human Review Checklist for Authorized Administrator

- [ ] Confirm that `CourseProfileReviewRequest` will include verifiable document citations in `evidenceMatrixReferences`.
- [ ] Ensure `relevanceJustifications` provides detailed academic reasoning for each weight category.
- [ ] Verify that external standards (ACM CS2023, ABET CAC) are supplemented with actual institutional syllabus documents.
- [ ] Review SME feedback on the questions listed in Section 7.
- [ ] Verify that the profile has **not** been approved or activated prior to complete review recording.
- [ ] Confirm `CourseProfileValidator.validateProfile()` passes without structural exceptions.

---

## 9. Explicit Approval & Governance Limitations

> ### MANDATORY GOVERNANCE NOTICE
> 1. **No Automated Approval**: This evidence mapping document does **NOT** constitute an approval decision.
> 2. **Lifecycle State**: CourseProfile ID 1 remains in `REVIEW` status.
> 3. **Activation Gate**: Activation via `POST /api/admin/course-profiles/1/activate` is **STRICTLY BLOCKED** until a formal review record with `decision: "APPROVED"` is submitted via `POST /api/admin/course-profiles/1/review`.
> 4. **Ethical Use Constraint**: CourseFit weights must be used solely for informative student exploration and career guidance. They must **never** be used as admissions screening, exclusionary filtering, or automated rejection criteria.
