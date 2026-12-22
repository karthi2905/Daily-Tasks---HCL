package com.technova.booksswagger.exception;

/**
 * Thrown when creating or updating a book with an ISBN that already exists in the catalog.
 */
public class DuplicateIsbnException extends RuntimeException {

    public DuplicateIsbnException(String isbn) {
        super("A book with ISBN " + isbn + " already exists");
    }
}
