package com.technova.booksvalidation.repository;

import com.technova.booksvalidation.dto.BookCreateRequest;
import com.technova.booksvalidation.dto.BookPatchRequest;
import com.technova.booksvalidation.exception.BookNotFoundException;
import com.technova.booksvalidation.model.Book;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory book repository for Day 30 validation & ProblemDetail API.
 */
@Repository
public class InMemoryValidatedBookRepository {

    private final Map<Long, Book> store = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong(0);

    public InMemoryValidatedBookRepository() {
        seedDefaults();
    }

    public void seedDefaults() {
        store.clear();
        seq.set(0);
        create(new BookCreateRequest("978-0-13-468599-1", "Effective Java", "Joshua Bloch", "Software", 2018, true));
        create(new BookCreateRequest("0-13-235088-2", "Clean Code", "Robert C. Martin", "Software", 2008, true));
    }

    public List<Book> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(Book::getId))
                .toList();
    }

    public Book findById(Long id) {
        Book book = store.get(id);
        if (book == null) {
            throw new BookNotFoundException(id);
        }
        return book;
    }

    public Book create(BookCreateRequest req) {
        long id = seq.incrementAndGet();
        Book book = new Book(id, req.isbn().trim(), req.title().trim(), req.author().trim(),
                req.genre().trim(), req.publishedYear(), req.available());
        store.put(id, book);
        return book;
    }

    public Book patch(Long id, BookPatchRequest patch) {
        Book existing = findById(id);
        if (patch.isbn() != null) {
            existing.setIsbn(patch.isbn().trim());
        }
        if (patch.title() != null) {
            existing.setTitle(patch.title().trim());
        }
        if (patch.author() != null) {
            existing.setAuthor(patch.author().trim());
        }
        if (patch.genre() != null) {
            existing.setGenre(patch.genre().trim());
        }
        if (patch.publishedYear() != null) {
            existing.setPublishedYear(patch.publishedYear());
        }
        if (patch.available() != null) {
            existing.setAvailable(patch.available());
        }
        return existing;
    }
}
