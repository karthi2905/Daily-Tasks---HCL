package com.technova.booksvalidation.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validates ISBN-10 (mod-11 check digit, allowing trailing 'X') and ISBN-13 (mod-10 check digit).
 */
public class IsbnValidator implements ConstraintValidator<ValidIsbn, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true; // Pair with @NotBlank when required
        }
        String normalized = value.replaceAll("[\\s-]+", "").toUpperCase();
        if (normalized.length() == 10) {
            return isValidIsbn10(normalized);
        }
        if (normalized.length() == 13) {
            return isValidIsbn13(normalized);
        }
        return false;
    }

    public static boolean isValidIsbn10(String isbn) {
        int sum = 0;
        for (int i = 0; i < 10; i++) {
            char ch = isbn.charAt(i);
            int digit;
            if (i == 9 && ch == 'X') {
                digit = 10;
            } else if (Character.isDigit(ch)) {
                digit = ch - '0';
            } else {
                return false;
            }
            sum += (10 - i) * digit;
        }
        return sum % 11 == 0;
    }

    public static boolean isValidIsbn13(String isbn) {
        if (!isbn.startsWith("978") && !isbn.startsWith("979")) {
            return false;
        }
        int sum = 0;
        for (int i = 0; i < 13; i++) {
            char ch = isbn.charAt(i);
            if (!Character.isDigit(ch)) {
                return false;
            }
            int digit = ch - '0';
            sum += (i % 2 == 0) ? digit : digit * 3;
        }
        return sum % 10 == 0;
    }
}
