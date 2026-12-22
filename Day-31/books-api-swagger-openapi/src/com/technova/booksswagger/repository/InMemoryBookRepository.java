package com.technova.booksswagger.repository;

import com.technova.booksswagger.dto.BookCreateRequest;
import com.technova.booksswagger.dto.BookPatchRequest;
import com.technova.booksswagger.exception.BookNotFoundException;
import com.technova.booksswagger.exception.DuplicateIsbnException;
import com.technova.booksswagger.model.Book;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe in-memory book repository enforcing unique normalized ISBNs.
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

    public List<Book> search(String genre, Boolean available) {
        return store.values().stream()
                .filter(b -> genre == null || b.getGenre().equalsIgnoreCase(genre))
                .filter(b -> available == null || b.isAvailable() == available)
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
        String normalizedIsbn = normalizeIsbn(req.isbn());
        boolean exists = store.values().stream()
                .anyMatch(b -> normalizeIsbn(b.getIsbn()).equals(normalizedIsbn));
        if (exists) {
            throw new DuplicateIsbnException(req.isbn().trim());
        }
        long id = seq.incrementAndGet();
        Book book = new Book(id, req.isbn().trim(), req.title().trim(), req.author().trim(),
                req.genre().trim(), req.publishedYear(), req.available());
        store.put(id, book);
        return book;
    }

    public Book replace(Long id, BookCreateRequest req) {
        findById(id);
        String normalizedIsbn = normalizeIsbn(req.isbn());
        boolean clash = store.values().stream()
                .anyMatch(b -> !b.getId().equals(id) && normalizeIsbn(b.getIsbn()).equals(normalizedIsbn));
        if (clash) {
            throw new DuplicateIsbnException(req.isbn().trim());
        }
        Book updated = new Book(id, req.isbn().trim(), req.title().trim(), req.author().trim(),
                req.genre().trim(), req.publishedYear(), req.available());
        store.put(id, updated);
        return updated;
    }

    public Book patch(Long id, BookPatchRequest patch) {
        Book existing = findById(id);
        if (patch.isbn() != null) {
            String normalizedIsbn = normalizeIsbn(patch.isbn());
            boolean clash = store.values().stream()
                    .anyMatch(b -> !b.getId().equals(id) && normalizeIsbn(b.getIsbn()).equals(normalizedIsbn));
            if (clash) {
                throw new DuplicateIsbnException(patch.isbn().trim());
            }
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

    private static String normalizeIsbn(String isbn) {
        return isbn.replaceAll("[\\s-]+", "").toUpperCase();
    }
}
