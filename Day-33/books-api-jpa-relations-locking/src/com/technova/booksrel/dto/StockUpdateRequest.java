package com.technova.booksrel.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record StockUpdateRequest(
        @NotNull(message = "availableCopies is required")
        @Min(value = 0, message = "availableCopies must be >= 0")
        Integer availableCopies,

        @NotNull(message = "version is required for optimistic locking")
        Long version
) {
}
