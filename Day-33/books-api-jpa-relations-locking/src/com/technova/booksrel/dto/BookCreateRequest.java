package com.technova.booksrel.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BookCreateRequest(
        @NotBlank(message = "ISBN must not be blank")
        @Size(max = 20)
        String isbn,

        @NotBlank(message = "Title must not be blank")
        @Size(min = 2, max = 160)
        String title,

        @NotBlank(message = "Genre must not be blank")
        @Size(max = 60)
        String genre,

        @NotNull
        @Min(1450)
        @Max(2100)
        Integer publishedYear,

        @NotNull
        @Min(0)
        Integer availableCopies
) {
}
