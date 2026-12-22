package com.technova.booksswagger.dto;

import com.technova.booksswagger.validation.ValidIsbn;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/**
 * Partial update payload for PATCH /api/books/{id}.
 */
@Schema(name = "BookPatchRequest", description = "Optional fields to partially update an existing book")
public record BookPatchRequest(
        @Schema(description = "Updated ISBN-10 or ISBN-13", example = "978-0-13-468599-1", nullable = true)
        @ValidIsbn
        String isbn,

        @Schema(description = "Updated book title", example = "Effective Java (3rd Edition)", nullable = true)
        @Size(min = 2, max = 120, message = "Title must be between 2 and 120 characters")
        String title,

        @Schema(description = "Updated author name", example = "Joshua Bloch", nullable = true)
        @Size(min = 2, max = 80, message = "Author must be between 2 and 80 characters")
        String author,

        @Schema(description = "Updated genre", example = "Software", nullable = true)
        String genre,

        @Schema(description = "Updated publication year", example = "2018", nullable = true)
        @Min(value = 1450, message = "Published year must be >= 1450")
        @Max(value = 2030, message = "Published year must be <= 2030")
        Integer publishedYear,

        @Schema(description = "Updated availability status", example = "false", nullable = true)
        Boolean available
) {
}
