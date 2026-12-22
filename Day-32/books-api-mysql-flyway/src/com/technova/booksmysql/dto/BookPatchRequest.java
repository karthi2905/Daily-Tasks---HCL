package com.technova.booksmysql.dto;

import com.technova.booksmysql.validation.ValidIsbn;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record BookPatchRequest(
        @ValidIsbn
        String isbn,

        @Size(min = 2, max = 160, message = "Title must be between 2 and 160 characters")
        String title,

        @Size(min = 2, max = 120, message = "Author must be between 2 and 120 characters")
        String author,

        @Size(max = 60, message = "Genre must be at most 60 characters")
        String genre,

        @Min(value = 1450, message = "Published year must be >= 1450")
        @Max(value = 2100, message = "Published year must be <= 2100")
        Integer publishedYear,

        Boolean available
) {
}
