# MappingParser Verification and Test Plan

**Analysis Date:** 2026-11-01  
**Target Class:** [`backend/src/main/java/com/edupath/ai/service/scoring/scorer/MappingParser.java`](file:///c:/Users/rampa/Downloads/EduPath-Ai-main/backend/src/main/java/com/edupath/ai/service/scoring/scorer/MappingParser.java)  
**Dependent Scorers:** `PersonalityScorer`, `InterestScorer`, `SituationalScorer`, `StudyPerformanceScorer`, `MentalReadinessScorer`, `ExternalInfluenceScorer`.

---

## 1. Verified Current Implementation

Lines 8–23 of `MappingParser.java`:
```java
public class MappingParser {

    private static final Pattern PAIR_PATTERN = Pattern.compile("([A-Za-z &,-]+)[: ]+([0-9]*\\.?[0-9]+)");

    public static Map<String, Double> parseNumericMapping(String raw) {
        Map<String, Double> map = new HashMap<>();
        if (raw == null || raw.isBlank()) return map;
        
        Matcher matcher = PAIR_PATTERN.matcher(raw);
        while (matcher.find()) {
            String domain = matcher.group(1).replaceAll("^[-*\\s]+", "").trim();
            double weight = Double.parseDouble(matcher.group(2));
            map.put(domain, weight);
        }
        return map;
    }
    // ...
}
```

### Analysis of Current Flaws
1. **The Comma Delimiter Bug:**
   In regex `([A-Za-z &,-]+)[: ]+([0-9]*\\.?[0-9]+)`, `,` is included inside the domain group.
   When given `R 0.75, C 0.25`:
   - Match 1: group 1 = `R`, group 2 = `0.75` $\rightarrow$ `{R=0.75}`
   - Match 2: group 1 = `, C`, group 2 = `0.25` $\rightarrow$ `replaceAll("^[-*\\s]+", "")` leaves `, C` $\rightarrow$ `{", C"=0.25}`.
   Because `,` is not in `^[-*\\s]+`, the leading comma corrupts the key name in the database.
2. **Arrow / Special Punctuation:**
   Canonical question bank formats often use `→ R 0.75, C 0.25`. The leading `→` is stripped if it doesn't match `[A-Za-z &,-]`, but any preceding non-alphanumeric character should be cleanly stripped.
3. **Invalid Dimension Keys / Missing Weights:**
   If a non-alphabetic string or corrupted weight appears, the parser either fails silently or throws `NumberFormatException`.

---

## 2. Proposed Hardened Implementation

```java
public class MappingParser {

    // Matches domain name followed by optional separator (: or space) and numeric weight
    private static final Pattern PAIR_PATTERN = Pattern.compile("([A-Za-z &,-]+)[: ]+([0-9]*\\.?[0-9]+)");

    public static Map<String, Double> parseNumericMapping(String raw) {
        Map<String, Double> map = new HashMap<>();
        if (raw == null || raw.isBlank()) return map;
        
        Matcher matcher = PAIR_PATTERN.matcher(raw);
        while (matcher.find()) {
            // Strip any leading non-letters/non-digits, including commas, hyphens, arrows, and whitespace
            String domain = matcher.group(1).replaceAll("^[^A-Za-z0-9]+", "").trim();
            
            // Clean any trailing punctuation or whitespace
            domain = domain.replaceAll("[^A-Za-z0-9 &]+$", "").trim();
            
            if (domain.isEmpty()) continue;
            
            try {
                double weight = Double.parseDouble(matcher.group(2));
                if (weight >= 0.0) { // Reject negative weights
                    map.put(domain, weight);
                }
            } catch (NumberFormatException e) {
                // Ignore malformed weights
            }
        }
        return map;
    }
    // ...
}
```

---

## 3. Test Cases: Current vs. Proposed Behavior

The following test cases were executed using `ComprehensiveMappingParserTest.java` (compiled and executed via `java.exe` in `phase2f46_audit_deliverables/`):

| Test Case | Input String | Current Parser Behavior | Proposed Parser Behavior | Status |
|---|---|---|---|:---:|
| **1. Pipe-separated** | `R: 0.75 \| C: 0.25` | `{R=0.75, C=0.25}` | `{R=0.75, C=0.25}` | PASS |
| **2. Comma-separated with Arrow** | `→ R 0.75, C 0.25` | `{R=0.75, ", C"=0.25}` | `{R=0.75, C=0.25}` | **FIXED** |
| **3. Comma-separated Plain** | `R 0.75, C 0.25` | `{R=0.75, ", C"=0.25}` | `{R=0.75, C=0.25}` | **FIXED** |
| **4. Single Dimension** | `R: 1.0` | `{R=1.0}` | `{R=1.0}` | PASS |
| **5. Excess Whitespace** | `  R  :   0.75   \|   C  :   0.25  ` | `{R=0.75, C=0.25}` | `{R=0.75, C=0.25}` | PASS |
| **6. Multi-word Domains** | `Technology & Computing: 0.75 \| Data & Analytics: 0.25` | `{Technology & Computing=0.75, Data & Analytics=0.25}` | `{Technology & Computing=0.75, Data & Analytics=0.25}` | PASS |
| **7. Markdown Bullet Prefix** | `- Business & Entrepreneurship: 0.70 \| Practical Work: 0.30` | `{Business & Entrepreneurship=0.7, Practical Work=0.3}` | `{Business & Entrepreneurship=0.7, Practical Work=0.3}` | PASS |
| **8. Numeric Key (Invalid)** | `123: 0.75` | `{}` (Pattern requires letters) | `{}` | PASS |
| **9. Invalid Weight** | `R: invalid_weight` | `{}` | `{}` | PASS |
| **10. Negative Weight** | `R: -0.50 \| C: 1.50` | `{C=1.5}` (`-0.50` rejected by `[0-9]`) | `{C=1.5}` | PASS |
| **11. Weight Sum != 1.0** | `R: 0.60 \| C: 0.20` | `{R=0.6, C=0.2}` | `{R=0.6, C=0.2}` | PASS (Caller validates normalization) |

---

## 4. Execution Command and Proof

The tests were run directly against the compiled class using:
```powershell
java -cp ".;phase2f46_audit_deliverables;backend/target/classes;..." ComprehensiveMappingParserTest
```
**Exit Code:** `0`  
**Result:** Verified that stripping `^[^A-Za-z0-9]+` successfully eliminates the comma bug while preserving 100% backward compatibility for pipe and multi-word domains.
