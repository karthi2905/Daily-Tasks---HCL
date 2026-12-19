package com.technova.booksapi.repository;

import com.technova.booksapi.dto.BookRequest;
import com.technova.booksapi.model.Book;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe in-memory store backed by ConcurrentHashMap and AtomicLong ID sequence.
 */
@Repository
public class InMemoryBookRepository {

    private final Map<Long, Book> store = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(0);

    public InMemoryBookRepository() {
        seedDefaults();
    }

    public void seedDefaults() {
        store.clear();
        idSequence.set(0);
        create(new BookRequest("Effective Java", "Joshua Bloch", "Software", 2018, true));
        create(new BookRequest("Clean Code", "Robert C. Martin", "Software", 2008, true));
        create(new BookRequest("Spring in Action", "Craig Walls", "Software", 2022, false));
        create(new BookRequest("Atomic Habits", "James Clear", "Productivity", 2018, true));
        create(new BookRequest("A Brief History of Time", "Stephen Hawking", "Science", 1988, true));
    }

    public List<Book> search(String title, String author, String genre, Boolean available) {
        return store.values().stream()
                .filter(b -> title == null || b.getTitle().toLowerCase().contains(title.toLowerCase()))
                .filter(b -> author == null || b.getAuthor().toLowerCase().contains(author.toLowerCase()))
                .filter(b -> genre == null || b.getGenre().equalsIgnoreCase(genre))
                .filter(b -> available == null || b.isAvailable() == available)
                .sorted(Comparator.comparing(Book::getId))
                .toList();
    }

    public Optional<Book> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public Book create(BookRequest request) {
        long id = idSequence.incrementAndGet();
        Book book = new Book(
                id,
                request.title(),
                request.author(),
                request.genre(),
                request.publishedYear(),
                request.available()
        );
        store.put(id, book);
        return book;
    }

    public Optional<Book> update(Long id, BookRequest request) {
        if (!store.containsKey(id)) {
            return Optional.empty();
        }
        Book updated = new Book(
                id,
                request.title(),
                request.author(),
                request.genre(),
                request.publishedYear(),
                request.available()
        );
        store.put(id, updated);
        return Optional.of(updated);
    }

    public boolean deleteById(Long id) {
        return store.remove(id) != null;
    }
}
