package com.technova.shapeinvoice.service;

import java.util.List;
import java.util.Objects;

/**
 * Cleans and validates user-supplied strings using Java 11 {@link String#strip()}
 * and {@link String#isBlank()}, handling both ASCII and Unicode whitespace.
 */
public class InputSanitizer {

    public String cleanRequiredText(String rawInput, String fieldName) {
        if (rawInput == null || rawInput.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be null or blank");
        }
        return rawInput.strip();
    }

    public String cleanOptionalText(String rawInput, String defaultValue) {
        if (rawInput == null || rawInput.isBlank()) {
            return defaultValue;
        }
        return rawInput.strip();
    }

    public List<String> cleanNonBlankEntries(List<String> rawEntries) {
        Objects.requireNonNull(rawEntries, "Entries list must not be null");
        return rawEntries.stream()
                .filter(entry -> entry != null && !entry.isBlank())
                .map(String::strip)
                .toList();
    }
}
