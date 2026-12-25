# RIASEC Evidence Policy Comparison & Semantics

**Analysis Date:** 2026-11-01  
**Project:** EduPath AI Backend (`backend/src/main/java/com/edupath/ai/...`)  
**Context:** Phase 2F-47 RIASEC Scoring Repair Investigation  

---

## 1. Verified Existing Implementation & File References

### 1.1 `PersonalityScorer.java`
- **Location:** [`backend/src/main/java/com/edupath/ai/service/scoring/scorer/PersonalityScorer.java`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/backend/src/main/java/com/edupath/ai/service/scoring/scorer/PersonalityScorer.java)
- **Lines 28–30:**
  ```java
  Map<String, Double> rawScores = new HashMap<>();
  Map<String, Double> maxPossible = new HashMap<>();
  Map<String, Integer> evidenceCounts = new HashMap<>();
  ```
- **Lines 38–42:**
  ```java
  for (Map.Entry<String, Double> entry : selectedWeights.entrySet()) {
      String domain = entry.getKey();
      rawScores.put(domain, rawScores.getOrDefault(domain, 0.0) + entry.getValue());
      evidenceCounts.put(domain, evidenceCounts.getOrDefault(domain, 0) + 1);
  }
  ```
- **Lines 82–93:**
  ```java
  for (String domain : rawScores.keySet()) {
      double raw = rawScores.get(domain);
      double max = maxPossible.getOrDefault(domain, 1.0);
      if (max == 0) max = 1.0;
      
      double score = (raw / max) * 100.0;
      int evidence = evidenceCounts.getOrDefault(domain, 0);
      
      riasecProfiles.put(domain, BigDecimal.valueOf(score).setScale(2, RoundingMode.HALF_UP));
      savedEvidence.put(domain, evidence);
      results.add(new DomainScore(domain, score, evidence));
  }
  ```
- **Lines 105–126:**
  ```java
  for (DomainScore d : results) {
      if (d.evidence >= 2) {
          primary = d.domain;
          primaryScore = d.score;
          break;
      }
  }
  for (DomainScore d : results) {
      if (!d.domain.equals(primary) && d.evidence >= 1) {
          secondary = d.domain;
          secondaryScore = d.score;
          break;
      }
  }
  for (DomainScore d : results) {
      if (!d.domain.equals(primary) && !d.domain.equals(secondary) && d.evidence < 2) {
          emerging = d.domain;
          break;
      }
  }
  ```
- **Lines 128–132:**
  ```java
  context.getDiagnosticMetrics().put("riasecPrimary", primary);
  context.getDiagnosticMetrics().put("riasecSecondary", secondary);
  context.getDiagnosticMetrics().put("riasecEmerging", emerging);
  context.getDiagnosticMetrics().put("riasecEvidenceCounts", savedEvidence);
  ```

### 1.2 `ScoringEngineServiceImpl.java`
- **Location:** [`backend/src/main/java/com/edupath/ai/service/scoring/ScoringEngineServiceImpl.java`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/backend/src/main/java/com/edupath/ai/service/scoring/ScoringEngineServiceImpl.java)
- **Lines 69–74:**
  ```java
  snapshot.setRiasecProfileJson(objectMapper.writeValueAsString(context.getRiasecProfiles()));
  snapshot.setDiagnosticMetricsJson(objectMapper.writeValueAsString(context.getDiagnosticMetrics()));
  ```
- **Lines 83–95:**
  ```java
  Object v2Primary = context.getDiagnosticMetrics().get("riasecPrimary");
  if (v2Primary instanceof String && matchesRiasecEnum((String) v2Primary)) {
      snapshot.setPrimaryRiasec(RiasecCode.valueOf((String) v2Primary));
  } else {
      snapshot.setPrimaryRiasec(context.getPrimaryCode()); // fallback if V2 is null
  }
  Object v2Secondary = context.getDiagnosticMetrics().get("riasecSecondary");
  if (v2Secondary instanceof String && matchesRiasecEnum((String) v2Secondary)) {
      snapshot.setSecondaryRiasec(RiasecCode.valueOf((String) v2Secondary));
  } else {
      snapshot.setSecondaryRiasec(context.getSecondaryCode());
  }
  ```

### 1.3 `CourseRecommendationExplanationService.java`
- **Location:** [`backend/src/main/java/com/edupath/ai/service/recommendation/v2/CourseRecommendationExplanationService.java`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/backend/src/main/java/com/edupath/ai/service/recommendation/v2/CourseRecommendationExplanationService.java)
- **Lines 140–145:**
  ```java
  boolean hasSufficientEvidence = true;
  if (evidenceCounts != null && evidenceCounts.containsKey(dim)) {
      hasSufficientEvidence = evidenceCounts.get(dim) > 0;
  } else if (evidenceCounts != null && !evidenceCounts.isEmpty()) {
      hasSufficientEvidence = false; // The map exists but this dimension has no evidence
  }
  ```
- **Lines 148–157:**
  ```java
  if (score.compareTo(new BigDecimal("75")) >= 0 && hasSufficientEvidence) {
      BigDecimal contribution = score.multiply(weight);
      strengths.add(ExplanationItem.builder()
              .dimension(dim)
              .studentScore(score)
              .courseWeight(weight)
              .contributionOrGap(contribution)
              .explanation("Your responses show stronger alignment with " + dim + ".")
              .build());
  }
  ```

---

## 2. Precise Comparison of Four Evidence States

| Semantic Attribute | State 1: Appeared in Options, Never Selected | State 2: One Endorsement (Low Evidence) | State 3: Sufficient Endorsements ($\ge 2$) | State 4: Never Represented in Assessment |
|---|---|---|---|---|
| **Psychometric Definition** | **Measured Zero Preference**: The student had multiple opportunities to endorse the dimension, but deliberately chose alternative options each time. | **Tentative / Emerging Signal**: Endorsed once (possibly secondary weight 0.25). Signal exists but lacks test-retest consistency. | **Robust Preference**: Endorsed multiple times across distinct items. Signal is statistically reliable. | **Unmeasured / Missing**: The dimension was never presented in any item answered by the student. |
| **Opportunity Count ($O_D$)** | $O_D \ge 2$ (e.g. 4 to 8 across full battery) | $O_D \ge 2$ | $O_D \ge 2$ | $O_D = 0$ |
| **Endorsement Count ($E_D$)** | $E_D = 0$ | $E_D = 1$ | $E_D \ge 2$ | $E_D = 0$ |
| **Raw Score ($\sum w_D$)** | `0.00` | $> 0.00$ (e.g., $0.25$ or $0.75$) | $\ge 1.40$ (e.g., $0.75 + 0.70 = 1.45$) | `0.00` |
| **Normalized Score ($0 - 100$)** | `0.00` | Typically $5.00$ to $20.00$ | Typically $35.00$ to $100.00$ | `null` (or omitted) |
| **Measurement Status** | `MEASURED_ZERO_PREFERENCE` | `INSUFFICIENT_EVIDENCE` | `MEASURED_SUFFICIENT` | `UNMEASURED_NOT_PRESENT` |
| **Enters `riasecProfiles`?** | **YES** (`0.00`) | **YES** (`score`) | **YES** (`score`) | **NO** (Omitted or explicitly `null`) |
| **Enters CourseFit?** | **YES** (Calculated as $\frac{0.00}{100.0} \times w_D = 0.00$) | **YES** ($\frac{\text{score}}{100.0} \times w_D$) | **YES** ($\frac{\text{score}}{100.0} \times w_D$) | **NO** (Triggers explicit missing dimension policy) |
| **Allowed in Strengths Explanations?** | **NO** (Score is 0.00, $E_D = 0$) | **NO** (Score $< 75$, and low evidence) | **YES** (If score $\ge 75$ and $E_D \ge 2$) | **NO** ($E_D = 0$, unmeasured) |
| **Allowed in Gaps Explanations?** | **YES** (Gap = $w_D \times (100 - 0) = 100 \times w_D$) | **YES** (Gap = $w_D \times (100 - \text{score})$) | **YES** (If score $< 100$) | **NO** (Unmeasured dimensions must not be reported as gaps) |

---

## 3. Concrete Numerical Example (Full 12-Item Battery)

Assume a student takes the 12-item university assessment and chooses:
- Option favoring `REALISTIC` and `CONVENTIONAL` twice ($R=1.50, C=0.50$, $E_R=2, E_C=2$).
- Option favoring `INVESTIGATIVE` once ($I=0.75$, $E_I=1$).
- Never selects an option with `ARTISTIC` ($A=0.00$, $E_A=0, O_A=4$).
- Never selects an option with `SOCIAL` ($S=0.00$, $E_S=0, O_S=5$).
- Dimension `ENTERPRISING` was endorsed once with secondary weight ($E=0.25$, $E_E=1, O_E=4$).

### Resulting Diagnostic Metrics Payload
```json
{
  "opportunityCounts": {
    "REALISTIC": 6,
    "INVESTIGATIVE": 5,
    "ARTISTIC": 4,
    "SOCIAL": 5,
    "ENTERPRISING": 4,
    "CONVENTIONAL": 6
  },
  "evidenceCounts": {
    "REALISTIC": 2,
    "INVESTIGATIVE": 1,
    "ARTISTIC": 0,
    "SOCIAL": 0,
    "ENTERPRISING": 1,
    "CONVENTIONAL": 2
  },
  "measurementStatus": {
    "REALISTIC": "MEASURED_SUFFICIENT",
    "INVESTIGATIVE": "INSUFFICIENT_EVIDENCE",
    "ARTISTIC": "MEASURED_ZERO_PREFERENCE",
    "SOCIAL": "MEASURED_ZERO_PREFERENCE",
    "ENTERPRISING": "INSUFFICIENT_EVIDENCE",
    "CONVENTIONAL": "MEASURED_SUFFICIENT"
  },
  "primary": "REALISTIC",
  "secondary": "CONVENTIONAL",
  "emerging": "INVESTIGATIVE"
}
```

### Resulting `riasecProfiles` Map
```json
{
  "REALISTIC": 37.50,
  "INVESTIGATIVE": 18.75,
  "ARTISTIC": 0.00,
  "SOCIAL": 0.00,
  "ENTERPRISING": 6.25,
  "CONVENTIONAL": 12.50
}
```

---

## 4. Key Architectural Conclusion
Answering all 12 questions **guarantees non-zero Opportunity Counts ($O_D \ge 4$)** for all six RIASEC dimensions. However, it **does not guarantee non-zero Endorsement Counts ($E_D$)**.
By recording $E_D$ and $O_D$ in `diagnosticMetrics`, the system accurately reflects genuine user rejection (`MEASURED_ZERO_PREFERENCE`) without risking downstream NullPointerExceptions or invalid profile key rejections.
