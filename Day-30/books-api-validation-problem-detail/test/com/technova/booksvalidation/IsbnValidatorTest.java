package com.technova.booksvalidation;

import com.technova.booksvalidation.validation.IsbnValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for custom @ValidIsbn ISBN-10 and ISBN-13 checksum validator.
 */
class IsbnValidatorTest {

    private final IsbnValidator validator = new IsbnValidator();

    @Test
    @DisplayName("Accepts valid hyphenated and compact ISBN-10 (including X) and ISBN-13")
    void acceptsValidIsbn10AndIsbn13() {
        assertTrue(validator.isValid("978-0-13-468599-1", null));
        assertTrue(validator.isValid("9780134685991", null));
        assertTrue(validator.isValid("978-1-449-37332-0", null));
        assertTrue(validator.isValid("0-13-235088-2", null));
        assertTrue(validator.isValid("0-8044-2957-X", null));
        assertTrue(validator.isValid(null, null)); // null allowed for optional PATCH fields
    }

    @Test
    @DisplayName("Rejects invalid check digits, wrong lengths, and non-978/979 ISBN-13 prefixes")
    void rejectsInvalidIsbns() {
        assertFalse(validator.isValid("978-0-13-468599-9", null));
        assertFalse(validator.isValid("0-13-235088-9", null));
        assertFalse(validator.isValid("12345", null));
        assertFalse(validator.isValid("", null));
        assertFalse(validator.isValid("9770134685991", null));
        assertFalse(validator.isValid("978-0-13-46859A-1", null));
    }
}
