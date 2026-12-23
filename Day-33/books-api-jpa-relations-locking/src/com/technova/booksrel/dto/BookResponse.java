package com.technova.booksrel.dto;

import com.technova.booksrel.entity.Book;

import java.time.LocalDateTime;

public record BookResponse(
        Long id,
        String isbn,
        String title,
        String genre,
        Integer publishedYear,
        Integer availableCopies,
        Long version,
        Long authorId,
        String authorName,
        LocalDateTime createdAt
) {
    public static BookResponse from(Book book) {
        return new BookResponse(
                book.getId(),
                book.getIsbn(),
                book.getTitle(),
                book.getGenre(),
                book.getPublishedYear(),
                book.getAvailableCopies(),
                book.getVersion(),
                book.getAuthor().getId(),
                book.getAuthor().getName(),
                book.getCreatedAt()
        );
    }
}
