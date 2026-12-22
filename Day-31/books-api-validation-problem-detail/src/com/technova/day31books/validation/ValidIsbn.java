package com.technova.day31books.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom Bean Validation annotation validating ISBN-10 (mod-11, trailing X allowed)
 * and ISBN-13 (978/979 prefix, mod-10 check digit). Null is allowed for optional PATCH fields.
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
