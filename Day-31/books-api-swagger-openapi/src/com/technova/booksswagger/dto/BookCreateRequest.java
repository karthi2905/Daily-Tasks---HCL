package com.technova.booksswagger.dto;

import com.technova.booksswagger.validation.ValidIsbn;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request payload for creating or replacing a book, documented with OpenAPI schemas and examples.
 */
@Schema(name = "BookCreateRequest", description = "Payload required to create or replace a book in the catalog")
public record BookCreateRequest(
        @Schema(description = "Valid ISBN-10 or ISBN-13 check-digit string", example = "978-1-449-37332-0")
        @NotBlank(message = "ISBN is required")
        @ValidIsbn
        String isbn,

        @Schema(description = "Book title (2 to 120 characters)", example = "Designing Data-Intensive Applications")
        @NotBlank(message = "Title is required")
        @Size(min = 2, max = 120, message = "Title must be between 2 and 120 characters")
        String title,

        @Schema(description = "Author full name (2 to 80 characters)", example = "Martin Kleppmann")
        @NotBlank(message = "Author is required")
        @Size(min = 2, max = 80, message = "Author must be between 2 and 80 characters")
        String author,

        @Schema(description = "Subject genre", example = "Systems")
        @NotBlank(message = "Genre is required")
        String genre,

        @Schema(description = "Publication year (1450..2030)", example = "2017")
        @NotNull(message = "Published year is required")
        @Min(value = 1450, message = "Published year must be >= 1450")
        @Max(value = 2030, message = "Published year must be <= 2030")
        Integer publishedYear,

        @Schema(description = "Availability flag", example = "true")
        @NotNull(message = "Available flag is required")
        Boolean available
) {
}
