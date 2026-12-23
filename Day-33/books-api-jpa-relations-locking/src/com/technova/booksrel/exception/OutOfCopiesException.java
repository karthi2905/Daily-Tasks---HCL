package com.technova.booksrel.exception;

public class OutOfCopiesException extends RuntimeException {
    public OutOfCopiesException(Long bookId, String title) {
        super("No available copies remaining to borrow for book #" + bookId + " (" + title + ")");
    }
}
