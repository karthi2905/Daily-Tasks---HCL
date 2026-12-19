package com.technova.booksapi.dto;

/**
 * Request payload for creating or replacing a book.
 */
public record BookRequest(
        String title,
        String author,
        String genre,
        int publishedYear,
        boolean available
) {
}
