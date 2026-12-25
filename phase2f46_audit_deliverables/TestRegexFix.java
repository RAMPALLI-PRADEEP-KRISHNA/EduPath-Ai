import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TestRegexFix {
    private static final Pattern PAIR_PATTERN = Pattern.compile("([A-Za-z &,-]+)[: ]+([0-9]*\\.?[0-9]+)");

    public static Map<String, Double> parseNumericMapping(String raw) {
        Map<String, Double> map = new HashMap<>();
        if (raw == null || raw.isBlank()) return map;

        Matcher matcher = PAIR_PATTERN.matcher(raw);
        while (matcher.find()) {
            String domain = matcher.group(1).replaceAll("^[-*,\\s→]+", "").trim();
            double weight = Double.parseDouble(matcher.group(2));
            map.put(domain, weight);
        }
        return map;
    }

    public static void main(String[] args) {
        String[] testStrings = {
            "→ R 0.75, C 0.25",
            "R 0.75, C 0.25",
            "R: 0.75 | C: 0.25",
            "R 0.75 | C 0.25",
            "  S 0.75, C 0.25",
            "Technology & Computing: 0.75 | Data & Analytics: 0.25"
        };
        for (String s : testStrings) {
            System.out.println("Input: [" + s + "] -> " + parseNumericMapping(s));
        }
    }
}
