package com.velora.entity;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Persists the bike specification map as JSON text so it stays portable across H2 and PostgreSQL.
 */
@Converter
public class SpecsConverter implements AttributeConverter<Map<String, String>, String> {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final TypeReference<LinkedHashMap<String, String>> MAP_TYPE =
            new TypeReference<>() {
            };

    @Override
    public String convertToDatabaseColumn(Map<String, String> specs) {
        if (specs == null || specs.isEmpty()) {
            return "{}";
        }
        try {
            return MAPPER.writeValueAsString(specs);
        } catch (JsonProcessingException ex) {
            throw new IllegalArgumentException("Could not serialize bike specs", ex);
        }
    }

    @Override
    public Map<String, String> convertToEntityAttribute(String value) {
        if (value == null || value.isBlank()) {
            return new LinkedHashMap<>();
        }
        try {
            return MAPPER.readValue(value, MAP_TYPE);
        } catch (JsonProcessingException ex) {
            throw new IllegalArgumentException("Could not deserialize bike specs", ex);
        }
    }
}
