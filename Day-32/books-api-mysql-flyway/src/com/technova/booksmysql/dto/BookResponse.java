package com.technova.booksmysql.dto;

import com.technova.booksmysql.entity.Book;

import java.time.LocalDateTime;

public record BookResponse(
        Long id,
        String isbn,
        String title,
        String author,
        String genre,
        Integer publishedYear,
        Boolean available,
        LocalDateTime createdAt
) {
    public static BookResponse from(Book book) {
        return new BookResponse(
                book.getId(),
                book.getIsbn(),
                book.getTitle(),
                book.getAuthor(),
                book.getGenre(),
                book.getPublishedYear(),
                book.getAvailable(),
                book.getCreatedAt()
        );
    }
}
