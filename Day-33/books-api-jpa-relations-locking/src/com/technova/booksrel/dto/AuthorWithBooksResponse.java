package com.technova.booksrel.dto;

import com.technova.booksrel.entity.Author;

import java.util.List;

public record AuthorWithBooksResponse(
        Long id,
        String name,
        String country,
        List<BookSummary> books
) {
    public record BookSummary(Long id, String isbn, String title, Integer publishedYear, Integer availableCopies, Long version) {
    }

    public static AuthorWithBooksResponse from(Author author) {
        List<BookSummary> summaries = author.getBooks().stream()
                .map(b -> new BookSummary(b.getId(), b.getIsbn(), b.getTitle(), b.getPublishedYear(), b.getAvailableCopies(), b.getVersion()))
                .toList();
        return new AuthorWithBooksResponse(author.getId(), author.getName(), author.getCountry(), summaries);
    }
}
