package com.technova.booksvalidation.dto;

import com.technova.booksvalidation.validation.ValidIsbn;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/**
 * Partial update DTO for PATCH /api/books/{id}; provided non-null fields are validated.
 */
public record BookPatchRequest(
        @ValidIsbn
        String isbn,

        @Size(min = 2, max = 120, message = "Title must be between 2 and 120 characters")
        String title,

        @Size(min = 2, max = 80, message = "Author must be between 2 and 80 characters")
        String author,

        String genre,

        @Min(value = 1450, message = "Published year must be >= 1450")
        @Max(value = 2030, message = "Published year must be <= 2030")
        Integer publishedYear,

        Boolean available
) {
}
