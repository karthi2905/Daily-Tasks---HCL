package com.technova.day31books.repository;

import com.technova.day31books.dto.BookCreateRequest;
import com.technova.day31books.dto.BookPatchRequest;
import com.technova.day31books.exception.BookNotFoundException;
import com.technova.day31books.model.Book;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe in-memory book repository for Day 31.
 */
@Repository
public class InMemoryBookRepository {

    private final Map<Long, Book> store = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong(0);

    public InMemoryBookRepository() {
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

    public Book replace(Long id, BookCreateRequest req) {
        findById(id);
        Book updated = new Book(id, req.isbn().trim(), req.title().trim(), req.author().trim(),
                req.genre().trim(), req.publishedYear(), req.available());
        store.put(id, updated);
        return updated;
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

    public void delete(Long id) {
        if (store.remove(id) == null) {
            throw new BookNotFoundException(id);
        }
    }
}
