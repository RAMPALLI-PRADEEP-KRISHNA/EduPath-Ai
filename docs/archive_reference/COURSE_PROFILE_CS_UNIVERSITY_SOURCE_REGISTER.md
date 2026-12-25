# University Source Register — Kalasalingam Academy of Research and Education (KARE)

---

## 1. Executive Summary

This source register documents the official university curriculum and academic regulation documents retrieved directly from the official portal of **Kalasalingam Academy of Research and Education (KARE)** (Deemed to be University u/s 3 of the UGC Act 1956), Anand Nagar, Krishnankoil, Tamil Nadu, India.

All documents have been downloaded into the local project directory `docs/university_sources/` for verifiable, page-level audit and evidence mapping.

---

## 2. Official Source Register & Retrieval Status

| Document Key | Document Title | Official Source URL | Local Storage Path | File Size | Page Count | Characters Extracted | Retrieval Status |
|---|---|---|---|---|---|---|---|
| **KARE-CSE-2021** | B.Tech CSE Curriculum and Syllabus 2021 | `https://kalasalingam.ac.in/wp-content/uploads/Curriculum/CSE%20CURRICULUM%20AND%20SYLLABUS%202021.pdf` | `docs/university_sources/CSE_2021.pdf` | 1,020,483 bytes | 369 | 543,635 | **SUCCESS** |
| **KARE-CSE-2018** | B.Tech CSE Curriculum 2018 (CBCS) | `https://www.kalasalingam.ac.in/wp-content/uploads/Curriculum/B.TECH._CSE_2018.pdf` | `docs/university_sources/CSE_2018.pdf` | 1,435,898 bytes | 300 | 410,740 | **SUCCESS** |
| **KARE-REG-2021** | KARE Academic (B.Tech) Regulations 2021 | `https://www.kalasalingam.ac.in/wp-content/uploads/2025/12/KARE_B.-Tech.-Academic-Regulations-2021.pdf` | `docs/university_sources/Academic_Regulations_2021.pdf` | 395,821 bytes | 56 | 55,079 | **SUCCESS** |
| **KARE-REG-2025** | KARE B.Tech Regulations 2025 | `https://www.kalasalingam.ac.in/wp-content/uploads/2025/12/R2025.pdf` | `docs/university_sources/Academic_Regulations_2025.pdf` | 21,373,389 bytes | 72 | 60,916 | **SUCCESS** |
| **KARE-REG-2018** | KARE B.Tech Regulations 2018 | `https://www.kalasalingam.ac.in/wp-content/uploads/2021/10/B.Tech-Regulation-2018-2.pdf` | `docs/university_sources/Academic_Regulations_2018.pdf` | 331,254 bytes | 40 | 56,924 | **SUCCESS** |

---

## 3. Applicable Regulation & Curriculum Verification

### Batch Applicability Analysis
1. **Academic Regulations 2021 (`KARE-REG-2021`, Page 7, Section 1c)**:
   - *"These regulations shall come into effect from the academic year 2021-22."*
   - Applicable to students admitted to B.Tech programmes from the **2021–22 admission batch onwards** up to the 2024–25 batch.
2. **B.Tech CSE Curriculum 2021 (`KARE-CSE-2021`, Pages 1–16)**:
   - Corresponds to the 2021 Regulations structure (160 total credits, 52 Program Core credits, 24 Program Elective credits across 6 streams, 16 Experiential Core credits).
3. **B.Tech Regulations 2025 (`KARE-REG-2025`, Page 8, Section 1c)**:
   - *"These shall come into effect from the academic year 2025-26."*
   - Approved by Academic Council on 29 July 2025. Does not apply to cohorts admitted between 2021 and 2024.
4. **Curriculum 2018 (`KARE-CSE-2018`)**:
   - Applicable to 2018–2020 batches; superseded by the 2021 curriculum for students admitted in 2021 or later.

### Batch Applicability Status: **UNVERIFIED FOR ACTIVE PRODUCTION COHORTS**
- **Finding**: The EduPath AI codebase does not store a student admission batch year on the `Student` entity or `QuizSession` entity. 
- **Assessment Baseline**: For auditing CourseProfile ID 1 (version 1.0), the **B.Tech CSE Curriculum 2021 (`KARE-CSE-2021`)** under **Academic Regulations 2021 (`KARE-REG-2021`)** is adopted as the primary reference, as it represents the active graduating curriculum cohort (2021–2025). The 2018 and 2025 regulations are evaluated for longitudinal stability.

---

## 4. Text Extraction & Quality Assurance

- All 5 PDF documents were parsed using Python `pypdf`.
- **Text Density**: Full programmatic text extraction was achieved across all files without scanned raster OCR degradation (over 1.1 million text characters extracted across all 5 files).
- Exact page numbers in subsequent audit documents correspond directly to the physical page indices of these downloaded files.
