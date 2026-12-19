package com.technova.booksvalidation.exception;

/**
 * Thrown when a requested Book ID does not exist in storage.
 */
public class BookNotFoundException extends RuntimeException {

    public BookNotFoundException(Long id) {
        super("Book with id " + id + " was not found");
    }
}
