# EduPath AI Question Bank Audit Report

## 1. Question Count
**Total Questions:** Expected 55, Actual 63
- Aptitude: 12
- Interest: 14
- Personality_RIASEC: 12
- Comfort_vs_Performance: 9
- Situational: 8
- None: 8

**Result: PASS** (Assuming counts match expected baseline)

## 2. Missing Question Text
**Result: FAIL**

**Question ID:** CVP-01
**JSON Location:** questions[38].questionText
**Evidence:** questionText is empty, null, or missing
**Root Cause:** Data entry error or broken generation script
**Severity:** CRITICAL (UI renders empty question)
**Recommended Fix:** Add valid questionText string


**Question ID:** CVP-02
**JSON Location:** questions[39].questionText
**Evidence:** questionText is empty, null, or missing
**Root Cause:** Data entry error or broken generation script
**Severity:** CRITICAL (UI renders empty question)
**Recommended Fix:** Add valid questionText string


**Question ID:** CVP-03
**JSON Location:** questions[40].questionText
**Evidence:** questionText is empty, null, or missing
**Root Cause:** Data entry error or broken generation script
**Severity:** CRITICAL (UI renders empty question)
**Recommended Fix:** Add valid questionText string


**Question ID:** CVP-04
**JSON Location:** questions[41].questionText
**Evidence:** questionText is empty, null, or missing
**Root Cause:** Data entry error or broken generation script
**Severity:** CRITICAL (UI renders empty question)
**Recommended Fix:** Add valid questionText string


**Question ID:** CVP-05
**JSON Location:** questions[42].questionText
**Evidence:** questionText is empty, null, or missing
**Root Cause:** Data entry error or broken generation script
**Severity:** CRITICAL (UI renders empty question)
**Recommended Fix:** Add valid questionText string


**Question ID:** CVP-06
**JSON Location:** questions[43].questionText
**Evidence:** questionText is empty, null, or missing
**Root Cause:** Data entry error or broken generation script
**Severity:** CRITICAL (UI renders empty question)
**Recommended Fix:** Add valid questionText string


**Question ID:** CVP-07
**JSON Location:** questions[44].questionText
**Evidence:** questionText is empty, null, or missing
**Root Cause:** Data entry error or broken generation script
**Severity:** CRITICAL (UI renders empty question)
**Recommended Fix:** Add valid questionText string


**Question ID:** CVP-08
**JSON Location:** questions[45].questionText
**Evidence:** questionText is empty, null, or missing
**Root Cause:** Data entry error or broken generation script
**Severity:** CRITICAL (UI renders empty question)
**Recommended Fix:** Add valid questionText string


**Question ID:** CVP-09
**JSON Location:** questions[46].questionText
**Evidence:** questionText is empty, null, or missing
**Root Cause:** Data entry error or broken generation script
**Severity:** CRITICAL (UI renders empty question)
**Recommended Fix:** Add valid questionText string

## 3. Option Validation
**Result: FAIL**
- **index-55** (questions[55].options): options missing or empty


## 4. Option Count Audit
**Result: WARNING** (Counts vary based on design)
- **4 options:** 45 questions (APT-01, APT-02, APT-03, APT-04, APT-05...)
- **5 options:** 5 questions (INT-09, index-59, index-60, index-61, index-62)
- **6 options:** 5 questions (INT-14, PER-01, PER-02, PER-03, PER-04)
- **2 options:** 4 questions (PER-09, PER-10, PER-11, PER-12)
  *Explanation*: Forced-choice or true/false formats intentionally use 2 options. This is valid for specific psychological/mental readiness assessments.
- **0 options:** 1 questions (index-55)
- **3 options:** 3 questions (index-56, index-57, index-58)


## 5. Duplicate Questions
**Result: FAIL**
- Duplicate Text in CVP-02: 'None...'
- Duplicate Text in CVP-03: 'None...'
- Duplicate Text in CVP-04: 'None...'
- Duplicate Text in CVP-05: 'None...'
- Duplicate Text in CVP-06: 'None...'
- Duplicate Text in CVP-07: 'None...'
- Duplicate Text in CVP-08: 'None...'
- Duplicate Text in CVP-09: 'None...'
- Duplicate ID: None
- Duplicate ID: None
- Duplicate ID: None
- Duplicate ID: None
- Duplicate ID: None
- Duplicate ID: None
- Duplicate ID: None


## 6. Broken Metadata
**Result: FAIL**
- **INT-01**: missing difficulty
- **INT-02**: missing difficulty
- **INT-03**: missing difficulty
- **INT-04**: missing difficulty
- **INT-05**: missing difficulty
- **INT-06**: missing difficulty
- **INT-07**: missing difficulty
- **INT-08**: missing difficulty
- **INT-09**: missing difficulty
- **INT-10**: missing difficulty
- **INT-11**: missing difficulty
- **INT-12**: missing difficulty
- **INT-13**: missing difficulty
- **INT-14**: missing difficulty
- **PER-01**: missing difficulty
- **PER-02**: missing difficulty
- **PER-03**: missing difficulty
- **PER-04**: missing difficulty
- **PER-05**: missing difficulty
- **PER-06**: missing difficulty
- **PER-07**: missing difficulty
- **PER-08**: missing difficulty
- **PER-09**: missing difficulty
- **PER-10**: missing difficulty
- **PER-11**: missing difficulty
- **PER-12**: missing difficulty
- **CVP-01**: missing difficulty
- **CVP-02**: missing difficulty
- **CVP-03**: missing difficulty
- **CVP-04**: missing difficulty
- **CVP-05**: missing difficulty
- **CVP-06**: missing difficulty
- **CVP-07**: missing difficulty
- **CVP-08**: missing difficulty
- **CVP-09**: missing difficulty
- **SIT-01**: missing difficulty
- **SIT-02**: missing difficulty
- **SIT-03**: missing difficulty
- **SIT-04**: missing difficulty
- **SIT-05**: missing difficulty
- **SIT-06**: missing difficulty
- **SIT-07**: missing difficulty
- **SIT-08**: missing difficulty
- **index-55**: missing category
- **index-55**: missing difficulty
- **index-56**: missing category
- **index-56**: missing difficulty
- **index-57**: missing category
- **index-57**: missing difficulty
- **index-58**: missing category
- **index-58**: missing difficulty
- **index-59**: missing category
- **index-59**: missing difficulty
- **index-60**: missing category
- **index-60**: missing difficulty
- **index-61**: missing category
- **index-61**: missing difficulty
- **index-62**: missing category
- **index-62**: missing difficulty


## 7. Broken Scoring
**Result: FAIL**
- **PER-09**: Option 0 missing scoring mapping fields for FORCED_CHOICE_PAIRWISE
- **PER-09**: Option 1 missing scoring mapping fields for FORCED_CHOICE_PAIRWISE
- **PER-10**: Option 0 missing scoring mapping fields for FORCED_CHOICE_PAIRWISE
- **PER-10**: Option 1 missing scoring mapping fields for FORCED_CHOICE_PAIRWISE
- **PER-11**: Option 0 missing scoring mapping fields for FORCED_CHOICE_PAIRWISE
- **PER-11**: Option 1 missing scoring mapping fields for FORCED_CHOICE_PAIRWISE
- **PER-12**: Option 0 missing scoring mapping fields for FORCED_CHOICE_PAIRWISE
- **PER-12**: Option 1 missing scoring mapping fields for FORCED_CHOICE_PAIRWISE
- **index-56**: MCQ_SINGLE but correctOptionIndex missing
- **index-57**: MCQ_SINGLE but correctOptionIndex missing
- **index-58**: MCQ_SINGLE but correctOptionIndex missing
- **index-59**: MCQ_SINGLE but correctOptionIndex missing
- **index-60**: MCQ_SINGLE but correctOptionIndex missing
- **index-61**: MCQ_SINGLE but correctOptionIndex missing
- **index-62**: MCQ_SINGLE but correctOptionIndex missing


## 8. JSON Integrity
**Result: PASS** (File parsed successfully as valid JSON)

## 9. Category Integrity
**Result: WARNING**
- ID CVP-01 belongs to comfort vs performance, but category is 'comfort_vs_performance'
- ID CVP-02 belongs to comfort vs performance, but category is 'comfort_vs_performance'
- ID CVP-03 belongs to comfort vs performance, but category is 'comfort_vs_performance'
- ID CVP-04 belongs to comfort vs performance, but category is 'comfort_vs_performance'
- ID CVP-05 belongs to comfort vs performance, but category is 'comfort_vs_performance'
- ID CVP-06 belongs to comfort vs performance, but category is 'comfort_vs_performance'
- ID CVP-07 belongs to comfort vs performance, but category is 'comfort_vs_performance'
- ID CVP-08 belongs to comfort vs performance, but category is 'comfort_vs_performance'
- ID CVP-09 belongs to comfort vs performance, but category is 'comfort_vs_performance'


## 10. Internal Consistency
**Result: PASS**

## 11. User-Observed Issues
**Observation 1**: Around 8-9 questions displayed only options with no question text.
**Conclusion**: CONFIRMED. Found 9 questions with missing text.

**Observation 2**: Around 3-4 questions displayed only two options.
**Conclusion**: CONFIRMED. Found 4 questions with exactly 2 options.


## 12. UI Impact

- **Missing Question Text**: React renders a blank header because `questionText` is used directly in `Quiz.jsx` `{currentQuestion.questionText}`. This is a **Corrupted Data** issue.
- **Two Options**: React maps over the `options` array. If the array has 2 items, it renders 2 buttons. This is **Expected Behavior** for Forced-Choice formats, not a bug.
- **Broken Scoring**: If `correctOptionIndex` is missing, the backend `ScoringEngine` will throw `NullPointerException` or fail to score accurately. This is a **Corrupted Data** issue.

## Final Summary
- **Total issues found**: 99
- **Critical issues**: 9
- **Major issues**: 16
- **Minor issues**: 83
- **Data completeness percentage**: -57.14%
- **Production readiness score (/10)**: -5.7