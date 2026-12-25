package com.edupath.ai;

import com.edupath.ai.service.scoring.scorer.MappingParser;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class VerifyCanonical48 {

    public static class ManifestEntry {
        public String questionId;
        public int optionIndex;
        public String optionLetter;
        public String fullOptionText;
        public String rawMarkdownMapping;
        public String canonicalMappingRaw;
        public List<String> dimensions;
        public Map<String, Double> weights;
        public double weightSum;
        public boolean textPreservedExactAcrossJsonAndV9;
    }

    public static void main(String[] args) throws Exception {
        File file = new File("phase2f46_audit_deliverables/full_48_audit_manifest.json");
        if (!file.exists()) {
            System.err.println("Manifest file not found: " + file.getAbsolutePath());
            System.exit(1);
        }

        ObjectMapper mapper = new ObjectMapper();
        List<ManifestEntry> entries = mapper.readValue(file, new TypeReference<List<ManifestEntry>>() {});

        System.out.println("Auditing " + entries.size() + " canonical options with MappingParser.parseCanonicalRiasecMapping...");

        int passed = 0;
        int failed = 0;

        for (ManifestEntry entry : entries) {
            try {
                // 1. Strict parsing
                Map<String, Double> parsed = MappingParser.parseCanonicalRiasecMapping(entry.canonicalMappingRaw);

                // 2. Expected dimensions match
                Set<String> parsedKeys = parsed.keySet();
                if (parsedKeys.size() != entry.dimensions.size() || !parsedKeys.containsAll(entry.dimensions)) {
                    throw new IllegalStateException("Dimension mismatch: expected " + entry.dimensions + ", got " + parsedKeys);
                }

                // 3. Expected weights match
                double sum = 0.0;
                for (Map.Entry<String, Double> expected : entry.weights.entrySet()) {
                    Double actual = parsed.get(expected.getKey());
                    if (actual == null || Math.abs(actual - expected.getValue()) > 0.0001) {
                        throw new IllegalStateException("Weight mismatch for " + expected.getKey() + ": expected " + expected.getValue() + ", got " + actual);
                    }
                    sum += actual;
                }

                // 4. Sum strictly equals 1.0
                if (Math.abs(sum - 1.0) > 0.001) {
                    throw new IllegalStateException("Weight sum error: " + sum);
                }

                // 5. Option text integrity
                if (entry.fullOptionText == null || entry.fullOptionText.isBlank()) {
                    throw new IllegalStateException("Option text is null or blank");
                }

                passed++;
                System.out.printf("  [OK] %s Opt %d (%s): %s -> %s%n",
                        entry.questionId, entry.optionIndex, entry.optionLetter, entry.canonicalMappingRaw, parsed);

            } catch (Exception e) {
                failed++;
                System.err.printf("  [FAIL] %s Opt %d (%s): %s -> %s%n",
                        entry.questionId, entry.optionIndex, entry.optionLetter, entry.canonicalMappingRaw, e.getMessage());
            }
        }

        System.out.println("\n========================================================");
        System.out.println("CANONICAL 48-OPTION STRICT AUDIT SUMMARY");
        System.out.println("========================================================");
        System.out.println("Total Options Audited: " + entries.size());
        System.out.println("Strictly Passed:       " + passed);
        System.out.println("Failed:                " + failed);
        System.out.println("========================================================");

        if (failed > 0) {
            System.err.println("AUDIT FAILED: Some mappings failed strict validation!");
            System.exit(1);
        } else {
            System.out.println("AUDIT SUCCESS: All 48 canonical mappings strictly verified!");
            System.exit(0);
        }
    }
}
