package com.technova.day31books.dto;

import com.technova.day31books.validation.ValidIsbn;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/**
 * Validated DTO for partial updates (PATCH /api/books/{id}).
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
