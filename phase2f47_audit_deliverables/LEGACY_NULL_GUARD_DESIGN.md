# Legacy Recommendation Engine Null Guard Design

**Target Class:** [`backend/src/main/java/com/edupath/ai/service/recommendation/RuleBasedRecommendationEngine.java`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/backend/src/main/java/com/edupath/ai/service/recommendation/RuleBasedRecommendationEngine.java)  
**Caller:** [`QuizSessionServiceImpl.java`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/backend/src/main/java/com/edupath/ai/service/impl/QuizSessionServiceImpl.java#L112) line 112  
**Root Incident:** HTTP 500 on quiz submission: `Cannot invoke "com.edupath.ai.entity.RiasecCode.name()" because "primary" is null`

---

## 1. Root Cause Inspection

In `RuleBasedRecommendationEngine.java`:
```java
// Lines 46-48:
RiasecCode primary = snapshot.getPrimaryRiasec();
RiasecCode secondary = snapshot.getSecondaryRiasec();
String hollandCode = primary.name() + secondary.name(); // Line 48: Throws NPE if primary is null!
```

In `QuizSessionServiceImpl.java`:
```java
// Line 111-115:
scoringEngineService.scoreSession(session);
ruleBasedRecommendationEngine.generateRecommendations(session, student); // Synchronous V1 call!

// Publish event for V2 recommendation generation AFTER_COMMIT
eventPublisher.publishEvent(new QuizSubmittedEvent(this, session.getId()));
```

When a quiz session finishes scoring, `QuizSessionServiceImpl` runs `ruleBasedRecommendationEngine.generateRecommendations(...)` synchronously.
If `primaryRiasec` is null in `FeatureSnapshot` (which occurs if personality scoring produces no primary code or is unmeasured), line 48 throws a NullPointerException, aborting the submission transaction before V2 recommendation generation can even be queued.

---

## 2. Minimal Defensive Guard Design

### Design Requirements
1. **Never call `.name()` on null.**
2. **Preserve existing V1 behavior** when valid primary and secondary RIASEC codes are present.
3. **Do not fabricate** synthetic RIASEC codes (e.g. do not guess "R" or "C").
4. **Do not silently swallow** errors without diagnostic visibility.
5. **Log a warning** and return a controlled empty list or graceful exit so V2 processing proceeds uninterrupted.

### Proposed Code Change
In `RuleBasedRecommendationEngine.java` lines 46–50:

```java
        // V1 Base Logic (Mapping RIASEC to Careers)
        RiasecCode primary = snapshot.getPrimaryRiasec();
        RiasecCode secondary = snapshot.getSecondaryRiasec();

        if (primary == null || secondary == null) {
            log.warn("Cannot generate V1 Rule-Based Recommendations for session {}: RIASEC primary ({}) or secondary ({}) is null. Skipping V1 recommendations.",
                    session.getId(), primary, secondary);
            return List.of();
        }

        String hollandCode = primary.name() + secondary.name();
```

---

## 3. Impact Analysis

1. **For V2 Assessments with RIASEC Repair (Normal Path):**
   - Once V15 is applied and `PersonalityScorer` generates primary and secondary RIASEC codes, `primary != null && secondary != null`.
   - V1 recommendations generate normally, exactly as intended.
2. **For Edge Cases / Unmeasured Assessments / Partial Quizzes:**
   - If a student completes an assessment without personality items or with unresolvable codes, V1 recommendations log a warning and return `List.of()`.
   - `QuizSessionServiceImpl.submitSession()` completes successfully without HTTP 500.
   - V2 Recommendation generation (via `QuizSubmittedEvent`) receives control and executes course fit recommendations.

---

## 4. Regression Test Specifications

```java
@Test
void testGenerateRecommendations_whenRiasecIsNull_shouldNotThrowNpeAndReturnEmptyList() {
    // Arrange
    FeatureSnapshot snapshot = FeatureSnapshot.builder()
            .primaryRiasec(null)
            .secondaryRiasec(null)
            .build();
    when(snapshotRepository.findByQuizSession(session)).thenReturn(Optional.of(snapshot));
    when(ruleVersionRepository.findByIsActiveTrue()).thenReturn(Optional.of(activeVersion));

    // Act
    List<Recommendation> recs = ruleBasedRecommendationEngine.generateRecommendations(session, student);

    // Assert
    assertNotNull(recs);
    assertTrue(recs.isEmpty());
    verify(recommendationRepository, never()).saveAll(any());
}

@Test
void testGenerateRecommendations_whenRiasecIsValid_shouldGenerateStandardRecommendations() {
    // Arrange
    FeatureSnapshot snapshot = FeatureSnapshot.builder()
            .primaryRiasec(RiasecCode.R)
            .secondaryRiasec(RiasecCode.I)
            .build();
    when(snapshotRepository.findByQuizSession(session)).thenReturn(Optional.of(snapshot));
    when(ruleVersionRepository.findByIsActiveTrue()).thenReturn(Optional.of(activeVersion));
    when(recommendationRepository.saveAll(any())).thenAnswer(i -> i.getArgument(0));

    // Act
    List<Recommendation> recs = ruleBasedRecommendationEngine.generateRecommendations(session, student);

    // Assert
    assertEquals(2, recs.size());
    assertEquals("RI", recs.get(0).getCode());
}
```
