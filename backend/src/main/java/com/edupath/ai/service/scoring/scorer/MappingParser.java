package com.edupath.ai.service.scoring.scorer;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MappingParser {

    private static final Pattern PAIR_PATTERN = Pattern.compile("([A-Za-z &,-]+)[: ]+([0-9]*\\.?[0-9]+)");
    private static final Pattern STRICT_PAIR_PATTERN = Pattern.compile("^([A-Za-z][A-Za-z &,-]*?)\\s*(?::|->|→|=>|\\s)\\s*([0-9]*\\.?[0-9]+)$");

    public static final Set<String> CANONICAL_RIASEC_KEYS = Set.of("R", "I", "A", "S", "E", "C");
    public static final double DEFAULT_WEIGHT_TOLERANCE = 0.001;

    public static Map<String, Double> parseCanonicalRiasecMapping(String raw) {
        return parseStrictMapping(raw, CANONICAL_RIASEC_KEYS, DEFAULT_WEIGHT_TOLERANCE);
    }

    public static Map<String, Double> parseStrictMapping(String raw) {
        return parseStrictMapping(raw, null, DEFAULT_WEIGHT_TOLERANCE);
    }

    public static Map<String, Double> parseStrictMapping(String raw, Set<String> allowedKeys) {
        return parseStrictMapping(raw, allowedKeys, DEFAULT_WEIGHT_TOLERANCE);
    }

    public static Map<String, Double> parseStrictMapping(String raw, Set<String> allowedKeys, double tolerance) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("Mapping string is null or empty");
        }
        String cleaned = raw.trim().replaceFirst("^[\\s\\-*→•]+", "");
        if (cleaned.isEmpty()) {
            throw new IllegalArgumentException("Mapping string contains only prefix characters: " + raw);
        }

        String[] parts;
        if (cleaned.contains("|")) {
            parts = cleaned.split("\\|", -1);
        } else if (cleaned.contains(",")) {
            parts = cleaned.split(",", -1);
        } else {
            parts = new String[]{cleaned};
        }

        Map<String, Double> result = new HashMap<>();
        double sum = 0.0;

        for (String part : parts) {
            String token = part.trim().replaceFirst("^[\\s\\-*→•]+", "").trim();
            if (token.isEmpty()) {
                throw new IllegalArgumentException("Empty token in mapping string: " + raw);
            }
            Matcher m = STRICT_PAIR_PATTERN.matcher(token);
            if (!m.matches()) {
                throw new IllegalArgumentException("Malformed token '" + token + "' in mapping: " + raw);
            }
            String key = m.group(1).trim();
            if (allowedKeys != null && !allowedKeys.contains(key)) {
                throw new IllegalArgumentException("Unknown dimension key '" + key + "' in mapping: " + raw);
            }
            if (result.containsKey(key)) {
                throw new IllegalArgumentException("Duplicate dimension key '" + key + "' in mapping: " + raw);
            }
            double weight;
            try {
                weight = Double.parseDouble(m.group(2));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid numeric weight in token: " + token, e);
            }
            if (weight <= 0.0 || Double.isNaN(weight) || Double.isInfinite(weight)) {
                throw new IllegalArgumentException("Weight must be positive in token: " + token);
            }
            result.put(key, weight);
            sum += weight;
        }

        if (Math.abs(sum - 1.0) > tolerance) {
            throw new IllegalArgumentException("Weights must sum to 1.0 (+/- " + tolerance + "), got " + sum + " for: " + raw);
        }
        return result;
    }

    public static Map<String, Double> parsePermissiveNumericMapping(String raw) {
        Map<String, Double> map = new HashMap<>();
        if (raw == null || raw.isBlank()) return map;

        Matcher matcher = PAIR_PATTERN.matcher(raw);
        while (matcher.find()) {
            String domain = matcher.group(1).replaceAll("^[^A-Za-z0-9]+", "").trim();
            domain = domain.replaceAll("[^A-Za-z0-9 &]+$", "").trim();
            if (domain.isEmpty()) continue;
            try {
                double weight = Double.parseDouble(matcher.group(2));
                if (weight > 0.0) {
                    map.put(domain, weight);
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return map;
    }

    public static Map<String, Double> parseNumericMapping(String raw) {
        return parsePermissiveNumericMapping(raw);
    }

    public static String parseCategoricalMapping(String raw) {
        if (raw == null || raw.isBlank()) return null;
        String[] parts = raw.split("[\n|]");
        for (String part : parts) {
            String cleaned = part.replaceAll("[-*\\s]+", "").trim();
            if (!cleaned.isEmpty() && !cleaned.contains("Signal measured") && !cleaned.contains("Why it's attractive")) {
                if (cleaned.matches("^[A-Z_]+$")) {
                    return cleaned;
                }
            }
        }
        Matcher m = Pattern.compile("([A-Z_]{3,})").matcher(raw);
        if (m.find()) return m.group(1);
        return raw.trim();
    }
}
