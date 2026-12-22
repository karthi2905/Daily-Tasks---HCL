package com.technova.booksmysql.repository;

import com.technova.booksmysql.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository demonstrating derived queries and custom @Query definitions
 * backed by the Flyway-managed MySQL 'books' table.
 */
public interface BookRepository extends JpaRepository<Book, Long> {

    // Derived queries
    List<Book> findByAuthorContainingIgnoreCase(String author);

    List<Book> findByGenreIgnoreCaseAndAvailable(String genre, boolean available);

    List<Book> findByGenreIgnoreCase(String genre);

    Optional<Book> findByIsbn(String isbn);

    boolean existsByIsbn(String isbn);

    // Custom JPQL @Query: available books published on or after minYear, newest first
    @Query("""
            SELECT b
            FROM Book b
            WHERE b.available = true
              AND b.publishedYear >= :minYear
            ORDER BY b.publishedYear DESC, b.title ASC
            """)
    List<Book> findAvailablePublishedSince(@Param("minYear") int minYear);

    // Custom JPQL @Query: case-insensitive keyword search across title, author, and genre
    @Query("""
            SELECT b
            FROM Book b
            WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(b.genre) LIKE LOWER(CONCAT('%', :keyword, '%'))
            ORDER BY b.id ASC
            """)
    List<Book> searchByKeyword(@Param("keyword") String keyword);

    // Custom native MySQL @Query: count currently available catalog books
    @Query(value = "SELECT COUNT(*) FROM books WHERE available = TRUE", nativeQuery = true)
    long countAvailableBooksNative();
}
