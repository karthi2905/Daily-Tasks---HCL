package com.technova.booksapi.repository;

import com.technova.booksapi.dto.CreateBookRequest;
import com.technova.booksapi.dto.PatchBookRequest;
import com.technova.booksapi.model.Author;
import com.technova.booksapi.model.Book;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe in-memory storage for Authors and Books.
 */
@Repository
public class LibraryStore {

    private final Map<Long, Author> authors = new ConcurrentHashMap<>();
    private final Map<Long, Book> books = new ConcurrentHashMap<>();
    private final AtomicLong bookSeq = new AtomicLong(0);

    public LibraryStore() {
        seedDefaults();
    }

    public void seedDefaults() {
        authors.clear();
        books.clear();
        bookSeq.set(0);

        authors.put(1L, new Author(1L, "Joshua Bloch", "USA"));
        authors.put(2L, new Author(2L, "Robert C. Martin", "USA"));
        authors.put(3L, new Author(3L, "Martin Kleppmann", "UK"));

        createBookForAuthor(1L, "Effective Java", "Software", 2018, true);
        createBookForAuthor(1L, "Java Puzzlers", "Software", 2005, true);
        createBookForAuthor(2L, "Clean Code", "Software", 2008, true);
        createBookForAuthor(3L, "Designing Data-Intensive Applications", "Systems", 2017, true);
    }

    public Optional<Author> findAuthorById(Long authorId) {
        return Optional.ofNullable(authors.get(authorId));
    }

    public List<Book> findAllBooks() {
        return books.values().stream()
                .sorted(Comparator.comparing(Book::getId))
                .toList();
    }

    public Optional<Book> findBookById(Long id) {
        return Optional.ofNullable(books.get(id));
    }

    public List<Book> findBooksByAuthor(Long authorId) {
        return books.values().stream()
                .filter(b -> b.getAuthorId().equals(authorId))
                .sorted(Comparator.comparing(Book::getId))
                .toList();
    }

    public Optional<Book> createBook(CreateBookRequest req) {
        return createBookForAuthor(req.authorId(), req.title(), req.genre(), req.publishedYear(), req.available());
    }

    public Optional<Book> createBookForAuthor(Long authorId, String title, String genre, int year, boolean available) {
        Author author = authors.get(authorId);
        if (author == null) {
            return Optional.empty();
        }
        long id = bookSeq.incrementAndGet();
        Book book = new Book(id, authorId, title, author.getName(), genre, year, available);
        books.put(id, book);
        return Optional.of(book);
    }

    public Optional<Book> patchBook(Long id, PatchBookRequest patch) {
        Book existing = books.get(id);
        if (existing == null) {
            return Optional.empty();
        }
        if (patch.title() != null) {
            existing.setTitle(patch.title());
        }
        if (patch.genre() != null) {
            existing.setGenre(patch.genre());
        }
        if (patch.publishedYear() != null) {
            existing.setPublishedYear(patch.publishedYear());
        }
        if (patch.available() != null) {
            existing.setAvailable(patch.available());
        }
        return Optional.of(existing);
    }

    public boolean deleteBook(Long id) {
        return books.remove(id) != null;
    }
}
