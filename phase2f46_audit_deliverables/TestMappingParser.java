import com.edupath.ai.service.scoring.scorer.MappingParser;
import java.util.Map;

public class TestMappingParser {
    public static void main(String[] args) {
        String[] testStrings = {
            "→ R 0.75, C 0.25",
            "R 0.75, C 0.25",
            "R: 0.75 | C: 0.25",
            "R 0.75 | C 0.25",
            "  S 0.75, C 0.25"
        };
        for (String s : testStrings) {
            Map<String, Double> map = MappingParser.parseNumericMapping(s);
            System.out.println("Input: [" + s + "] -> " + map);
        }
    }
}
