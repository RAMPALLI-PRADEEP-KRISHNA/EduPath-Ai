import java.util.*;
import java.util.regex.*;

public class ComprehensiveMappingParserTest {

    // Current implementation
    private static final Pattern CURRENT_PATTERN = Pattern.compile("([A-Za-z &,-]+)[: ]+([0-9]*\\.?[0-9]+)");

    public static Map<String, Double> parseCurrent(String raw) {
        Map<String, Double> map = new HashMap<>();
        if (raw == null || raw.isBlank()) return map;
        Matcher matcher = CURRENT_PATTERN.matcher(raw);
        while (matcher.find()) {
            String domain = matcher.group(1).replaceAll("^[-*\\s]+", "").trim();
            double weight = Double.parseDouble(matcher.group(2));
            map.put(domain, weight);
        }
        return map;
    }

    // Proposed implementation: strips leading punctuation (-, *, comma, space, arrow) and trims trailing punctuation
    public static Map<String, Double> parseProposed(String raw) {
        Map<String, Double> map = new HashMap<>();
        if (raw == null || raw.isBlank()) return map;
        Matcher matcher = CURRENT_PATTERN.matcher(raw);
        while (matcher.find()) {
            String rawDomain = matcher.group(1);
            // Strip leading non-letters/delimiters (like -, *, comma, arrow, space)
            String domain = rawDomain.replaceAll("^[^A-Za-z]+", "")
                                     .replaceAll("[,:]+$", "")
                                     .trim();
            if (domain.isEmpty()) continue;
            try {
                double weight = Double.parseDouble(matcher.group(2));
                map.put(domain, weight);
            } catch (NumberFormatException e) {
                // ignore invalid weight
            }
        }
        return map;
    }

    public static void main(String[] args) {
        String[] testCases = {
            "R: 0.75 | C: 0.25",
            "→ R 0.75, C 0.25",
            "R 0.75, C 0.25",
            "R: 1.0",
            "  R  :   0.75   |   C  :   0.25  ",
            "Technology & Computing: 0.75 | Data & Analytics: 0.25",
            "- Business & Entrepreneurship: 0.70 | Practical, Skilled & Applied Work: 0.30\n- **Signal measured:** ...",
            "123: 0.75",
            "R: invalid_weight",
            "R: 0.60 | C: 0.20", // doesn't sum to 1.0
            "R: -0.50 | C: 1.50"
        };

        for (String tc : testCases) {
            System.out.println("--------------------------------------------------");
            System.out.println("INPUT: " + tc.replace("\n", "\\n"));
            Map<String, Double> cur = parseCurrent(tc);
            Map<String, Double> prop = parseProposed(tc);
            System.out.println("  CURRENT : " + cur);
            System.out.println("  PROPOSED: " + prop);
        }
    }
}
