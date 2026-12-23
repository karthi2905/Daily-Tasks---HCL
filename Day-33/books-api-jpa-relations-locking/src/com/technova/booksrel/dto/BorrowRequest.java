package com.technova.booksrel.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BorrowRequest(
        @NotBlank(message = "Borrower name must not be blank")
        @Size(max = 120, message = "Borrower name must be at most 120 characters")
        String borrowerName,

        boolean simulateFailure
) {
}
