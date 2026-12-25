# Evaluation of Three CourseFit Policies

**Analysis Date:** 2026-11-01  
**Target:** CourseFit Calculation & Profile Integration  
**Reference Code:** [`backend/src/main/java/com/edupath/ai/service/recommendation/v2/CourseFitCalculator.java`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/backend/src/main/java/com/edupath/ai/service/recommendation/v2/CourseFitCalculator.java)

---

## 1. Frozen CourseFit Formula Review

Lines 105–124 of `CourseFitCalculator.java` implement the frozen dimension scoring formula:

$$\text{DimensionScore} = 100.0 \times \sum_{d \in \text{CourseWeights}} \left( \frac{\text{StudentScore}_d}{100.0} \times w_{\text{course}, d} \right)$$

And total course fit:
$$\text{OverallFit} = \sum_{D \in \{\text{Interest}, \text{Aptitude}, \text{RIASEC}, \text{Study}, \text{Situational}\}} W_D \times \text{DimensionScore}_D$$

Before calculating, lines 63–76 validate student keys:
```java
private void checkStudentKeys(Map<String, Double> studentScores, String dimension) {
    if (studentScores == null || studentScores.isEmpty()) {
        throw new IllegalArgumentException("Student scores cannot be null or empty for " + dimension);
    }
    for (String key : studentScores.keySet()) {
        if (!RiasecCode.isValid(key)) {
            throw new IllegalArgumentException("Invalid RIASEC code: " + key);
        }
    }
}
```

---

## 2. In-Depth Evaluation of the Three Policies

### Policy A: All Six Dimensions Receive Numerical Scores, Unendorsed Assigned Zero
- **Description:** For every assessment where the RIASEC battery was administered, all 6 RIASEC dimensions ($R, I, A, S, E, C$) are output to `riasecProfiles`. Dimensions with $E_D = 0$ receive `0.00`.
- **Mathematical Consequences:**
  - $\frac{0.00}{100.0} \times w_{\text{course}, d} = 0.00$.
  - The student simply contributes 0 toward courses requiring high affinity in that dimension.
  - No division-by-zero or NaN risk.
- **Course Weights Status:** 100% unchanged. Course profile weights remain intact.
- **Distortion Evaluation:** Zero mathematical distortion. An unendorsed dimension represents a student who chose not to endorse that dimension when presented with multiple alternatives.
- **Explanation Impact:** `CourseRecommendationExplanationService` checks `hasSufficientEvidence` (requires $E_D > 0$). An unendorsed dimension ($E_D = 0$, score = 0) can **never** be labeled as a strength. It correctly surfaces as a potential gap or unaligned area if the course requires it.
- **Code Changes Required:** Only `PersonalityScorer.java` (ensure all 6 canonical dimensions exist in `riasecProfiles`).
- **Backward Compatibility:** 100% compatible with existing `FeatureSnapshot.riasecProfileJson` schema and `CourseFitCalculator`.

### Policy B: Only Sufficiently Measured Dimensions Receive Scores, Explicit Missing-Evidence Policy
- **Description:** Only dimensions with $E_D \ge 1$ (or $E_D \ge 2$) receive numerical scores in `riasecProfiles`. Unendorsed dimensions are omitted from the map.
- **Mathematical Consequences:**
  - In `CourseFitCalculator.java` line 112:
    ```java
    Double studentScore = studentScores.get(subDimension);
    if (studentScore == null) {
        continue;
    }
    ```
  - When `studentScore == null`, the dimension is skipped, meaning its product is effectively treated as `0.00` in the sum.
  - However, if **all** dimensions are missing or unmeasured, `checkStudentKeys` throws `IllegalArgumentException: Student scores cannot be null or empty for RIASEC`.
  - If a course weight was 0.30 for `ARTISTIC`, and `ARTISTIC` is missing, the denominator is not adjusted, so the maximum attainable score for that course drops to 70%.
- **Course Weights Status:** Unchanged in DB, but dynamically creates non-comparable effective maximum scores between students unless dynamic renormalization is introduced.
- **Dynamic Renormalization Risk:** Dynamic renormalization would require altering the frozen `CourseFitCalculator` class, which is explicitly prohibited.
- **Explanation Impact:** If omitted, `CourseRecommendationExplanationService` line 137 uses `getOrDefault(dim, BigDecimal.ZERO)`. However, diagnostics metadata could become decoupled.
- **Code Changes Required:** Changes required across `PersonalityScorer`, `CourseFitCalculator`, and `CourseRecommendationExplanationService`.

### Policy C: Scores Available for Calculation, Evidence Confidence Separately Represented & Used in Explanations (Recommended)
- **Description:**
  - All 6 dimensions receive calculated scores ($0.00$ for unendorsed when opportunity count $O_D > 0$).
  - Full evidence confidence metadata (`opportunityCounts`, `evidenceCounts`, `measurementStatus`) is serialized into `diagnosticMetricsJson`.
  - `CourseFitCalculator` runs deterministically without changes to the frozen formula.
  - `CourseRecommendationExplanationService` uses `evidenceCounts` to qualify recommendations:
    - Never recommend unevidenced dimensions as strengths.
    - Flag overall recommendation confidence as lower if secondary or primary dimensions have $E_D < 2$.
- **Mathematical Consequences:**
  - Preserves exact linear additivity:
    $$\text{Score} = \sum w_i \cdot s_i$$
  - Eliminates crashes from missing keys.
  - Does not alter CourseFit weights or introduce runtime renormalization.
- **Course Weights Status:** 100% preserved.
- **Explanation Impact:** Explanations remain accurate and nuanced. High scores with low evidence are tempered; zero scores with zero endorsements are recognized as natural preferences rather than scoring defects.
- **Code Changes Required:**
  1. `PersonalityScorer.java`: populate all 6 RIASEC codes, serialize `opportunityCounts` and `measurementStatus`.
  2. `CourseRecommendationExplanationService.java`: already has evidence-checking logic (`lines 140-145`), perfectly aligning with this structure.

---

## 3. Comparison Matrix

| Evaluation Criteria | Policy A (Scores with Zeros) | Policy B (Missing Dimensions) | Policy C (Scores + Separate Confidence) |
|---|:---:|:---:|:---:|
| **Preserves Frozen CourseFit Formula?** | YES | NO (requires renormalization or penalizes max score) | **YES** |
| **Prevents Runtime Exceptions?** | YES | NO (risks empty map exception) | **YES** |
| **Preserves Pilot Course Weights?** | YES | NO (skipping weights distorts scale) | **YES** |
| **Prevents False Strengths in Explanations?** | Partial (score 0 prevents strength, but no confidence flag) | Partial | **YES (Fully gated by `evidenceCounts`)** |
| **Backward Compatibility with FeatureSnapshot?** | High | Low | **High (Uses existing `diagnosticMetricsJson`)** |
| **Human Approval Feasibility** | Viable | Requires Formula Change | **Strongly Recommended** |

---

## 4. Final Recommendation

**Adopt Policy C.**  
Policy C strictly honors the project constraint that **the CourseFit formula is frozen and course weights must not be modified or renormalized**. It provides complete numerical inputs to `CourseFitCalculator` while capturing psychometric confidence in `diagnosticMetricsJson` to maintain rigorous, explainable recommendations.
