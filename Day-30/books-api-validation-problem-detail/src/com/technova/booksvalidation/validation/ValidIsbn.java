package com.technova.booksvalidation.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom Bean Validation constraint verifying valid ISBN-10 or ISBN-13 checksums
 * (accepts hyphenated or plain formats; null values are permitted for optional PATCH fields).
 */
@Documented
@Constraint(validatedBy = IsbnValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidIsbn {

    String message() default "Invalid ISBN: must be a valid ISBN-10 or ISBN-13 check digit";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
