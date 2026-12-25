package com.edupath.ai.util;

import com.edupath.ai.entity.course.StudyPairWeight;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ProfileJsonUtils {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private ProfileJsonUtils() {}

    public static Map<String, BigDecimal> parseBigDecimalMap(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyMap();
        }
        try {
            Map<String, BigDecimal> raw = MAPPER.readValue(json, new TypeReference<>() {});
            return raw != null ? Collections.unmodifiableMap(new LinkedHashMap<>(raw)) : Collections.emptyMap();
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Invalid weight JSON map", e);
        }
    }

    public static Map<String, StudyPairWeight> parseStudyPairMap(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyMap();
        }
        try {
            Map<String, StudyPairWeight> raw = MAPPER.readValue(json, new TypeReference<>() {});
            if (raw == null) {
                return Collections.emptyMap();
            }
            Map<String, StudyPairWeight> normalized = new LinkedHashMap<>();
            for (Map.Entry<String, StudyPairWeight> entry : raw.entrySet()) {
                StudyPairWeight w = entry.getValue();
                if (w != null && (w.getLeftDimension() == null || w.getLeftDimension().isBlank())) {
                    w.setLeftDimension(entry.getKey());
                }
                normalized.put(entry.getKey(), w);
            }
            return Collections.unmodifiableMap(normalized);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Invalid study weights JSON map", e);
        }
    }

    public static <T> T fromJson(String json, Class<T> clazz) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return MAPPER.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Invalid JSON for " + clazz.getSimpleName(), e);
        }
    }

    public static String toJson(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return MAPPER.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to serialize JSON", e);
        }
    }
}
