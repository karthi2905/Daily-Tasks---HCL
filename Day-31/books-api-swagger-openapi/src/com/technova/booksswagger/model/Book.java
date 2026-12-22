package com.technova.booksswagger.model;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Book catalog entity annotated with OpenAPI descriptions and examples.
 */
@Schema(name = "Book", description = "Book resource returned by the Books Catalog API")
public class Book {

    @Schema(description = "Unique numeric identifier assigned to the book", example = "1")
    private Long id;

    @Schema(description = "Validated ISBN-10 or ISBN-13 identifier", example = "978-0-13-468599-1")
    private String isbn;

    @Schema(description = "Full title of the book", example = "Effective Java")
    private String title;

    @Schema(description = "Primary author name", example = "Joshua Bloch")
    private String author;

    @Schema(description = "Book category or genre", example = "Software")
    private String genre;

    @Schema(description = "Four-digit publication year", example = "2018")
    private int publishedYear;

    @Schema(description = "Whether at least one copy is available for checkout", example = "true")
    private boolean available;

    public Book() {
    }

    public Book(Long id, String isbn, String title, String author, String genre, int publishedYear, boolean available) {
        this.id = id;
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.publishedYear = publishedYear;
        this.available = available;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public int getPublishedYear() {
        return publishedYear;
    }

    public void setPublishedYear(int publishedYear) {
        this.publishedYear = publishedYear;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}
