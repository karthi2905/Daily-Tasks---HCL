package com.technova.booksrel.dto;

import java.time.LocalDateTime;

public record BorrowResponse(
        Long borrowRecordId,
        Long bookId,
        String bookTitle,
        String borrowerName,
        Integer remainingCopies,
        Long bookVersion,
        LocalDateTime borrowedAt
) {
}
