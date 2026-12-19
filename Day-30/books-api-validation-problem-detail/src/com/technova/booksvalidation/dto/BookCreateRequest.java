package com.technova.booksvalidation.dto;

import com.technova.booksvalidation.validation.ValidIsbn;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Validated request DTO for POST /api/books and PUT /api/books/{id}.
 */
public record BookCreateRequest(
        @NotBlank(message = "ISBN is required")
        @ValidIsbn
        String isbn,

        @NotBlank(message = "Title is required")
        @Size(min = 2, max = 120, message = "Title must be between 2 and 120 characters")
        String title,

        @NotBlank(message = "Author is required")
        @Size(min = 2, max = 80, message = "Author must be between 2 and 80 characters")
        String author,

        @NotBlank(message = "Genre is required")
        String genre,

        @NotNull(message = "Published year is required")
        @Min(value = 1450, message = "Published year must be >= 1450")
        @Max(value = 2030, message = "Published year must be <= 2030")
        Integer publishedYear,

        @NotNull(message = "Available flag is required")
        Boolean available
) {
}
