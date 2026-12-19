package com.technova.booksapi.dto;

/**
 * Payload for creating or fully replacing a book.
 */
public record CreateBookRequest(
        Long authorId,
        String title,
        String genre,
        int publishedYear,
        boolean available
) {
}
