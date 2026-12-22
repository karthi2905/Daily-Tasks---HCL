package com.technova.day31books.exception;

/**
 * Thrown when a requested Book ID is not found.
 */
public class BookNotFoundException extends RuntimeException {

    public BookNotFoundException(Long id) {
        super("Book with id " + id + " was not found");
    }
}
