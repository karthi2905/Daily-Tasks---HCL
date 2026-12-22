package com.technova.booksswagger.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * OpenAPI schema documentation model matching the RFC 9457 ProblemDetail JSON payload.
 */
@Schema(name = "ProblemDetailResponse", description = "RFC 9457 ProblemDetail error response returned by GlobalExceptionHandler")
public record ApiErrorProblem(
        @Schema(description = "URI reference identifying the problem type", example = "https://api.technova.com/errors/validation")
        String type,

        @Schema(description = "Short human-readable summary of the problem", example = "Validation Failed")
        String title,

        @Schema(description = "HTTP status code", example = "400")
        int status,

        @Schema(description = "Detailed explanation of the error", example = "Request validation failed for 2 field(s)")
        String detail,

        @Schema(description = "Request path where the error occurred", example = "/api/books")
        String instance,

        @Schema(description = "ISO-8601 UTC timestamp", example = "2026-12-22T09:00:00Z")
        String timestamp,

        @Schema(description = "Optional list of field-level validation errors")
        List<FieldErrorItem> errors
) {
    @Schema(name = "FieldErrorItem", description = "Field-level validation failure item")
    public record FieldErrorItem(
            @Schema(description = "Name of the invalid request field", example = "isbn")
            String field,
            @Schema(description = "Rejected input value", example = "978-0-13-468599-9")
            Object rejectedValue,
            @Schema(description = "Validation failure reason", example = "Invalid ISBN: must be a valid ISBN-10 or ISBN-13 check digit")
            String message
    ) {
    }
}
