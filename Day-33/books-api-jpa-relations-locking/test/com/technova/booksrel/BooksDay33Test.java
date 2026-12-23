package com.technova.booksrel;

import com.technova.booksrel.dto.AuthorWithBooksResponse;
import com.technova.booksrel.dto.BorrowRequest;
import com.technova.booksrel.dto.BorrowResponse;
import com.technova.booksrel.dto.NPlusOneReport;
import com.technova.booksrel.dto.PagedBooksResponse;
import com.technova.booksrel.entity.Book;
import com.technova.booksrel.exception.BorrowProcessingException;
import com.technova.booksrel.repository.BookRepository;
import com.technova.booksrel.repository.BorrowRecordRepository;
import com.technova.booksrel.service.LibraryService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests verifying Author <-> Book bidirectional mapping, pagination/sorting,
 * N+1 fetch-join elimination, @Transactional borrow rollback, and @Version optimistic locking conflicts.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class BooksDay33Test {

    @Autowired
    private LibraryService service;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BorrowRecordRepository borrowRecordRepository;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Author <-> Book relationship supports bidirectional lookup and adding books")
    void authorBookRelationshipWorks() throws Exception {
        AuthorWithBooksResponse bloch = service.getAuthorWithBooks(1L);
        assertEquals("Joshua Bloch", bloch.name());
        assertEquals(2, bloch.books().size());

        mockMvc.perform(post("/api/authors/1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isbn\":\"978-0-321-34960-6\",\"title\":\"Java Concurrency in Practice\",\"genre\":\"Concurrency\",\"publishedYear\":2006,\"availableCopies\":4}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.authorId").value(1))
                .andExpect(jsonPath("$.authorName").value("Joshua Bloch"));

        assertEquals(3, service.getAuthorWithBooks(1L).books().size());
    }

    @Test
    @DisplayName("Paginated & sorted listing returns sorted slices with metadata")
    void paginatedAndSortedListingWorks() throws Exception {
        PagedBooksResponse page0 = service.listBooksPaged(
                PageRequest.of(0, 3, Sort.by(Sort.Direction.DESC, "publishedYear"))
        );
        assertEquals(3, page0.content().size());
        assertEquals(7, page0.totalElements());
        assertEquals(3, page0.totalPages());
        assertEquals("Spring in Action", page0.content().get(0).title());

        mockMvc.perform(get("/api/books")
                        .param("page", "1")
                        .param("size", "3")
                        .param("sort", "title,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.totalElements").value(7))
                .andExpect(jsonPath("$.content", hasSize(3)));
    }

    @Test
    @DisplayName("JOIN FETCH fixes N+1 lazy author loading down to 1 SQL query")
    void fetchJoinEliminatesNPlusOneQueries() throws Exception {
        NPlusOneReport report = service.measureNPlusOneVsFetchJoin();
        assertEquals(7, report.bookCount());
        assertTrue(report.nPlusOneSqlStatements() > 1,
                () -> "Expected N+1 statements > 1, got " + report.nPlusOneSqlStatements());
        assertEquals(1L, report.fetchJoinSqlStatements());
        assertTrue(report.queriesSaved() >= 4);

        mockMvc.perform(get("/api/books/diagnostics/n-plus-one"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fetchJoinSqlStatements").value(1));
    }

    @Test
    @DisplayName("Transactional borrow commits on success and rolls back both tables on failure")
    void transactionalBorrowCommitsAndRollsBack() throws Exception {
        BorrowResponse success = service.borrowBook(1L, new BorrowRequest("Alice", false));
        assertEquals(2, success.remainingCopies());
        assertEquals(1L, success.bookVersion());
        assertEquals(1L, borrowRecordRepository.count());

        assertThrows(BorrowProcessingException.class,
                () -> service.borrowBook(1L, new BorrowRequest("Bob", true)));

        Book persisted = bookRepository.findById(1L).orElseThrow();
        assertEquals(2, persisted.getAvailableCopies(), "Stock decrement must roll back on exception");
        assertEquals(1L, persisted.getVersion(), "Version must not advance on rollback");
        assertEquals(1L, borrowRecordRepository.count(), "BorrowRecord insert must roll back on exception");

        // Zero-copy book -> 409 Out of Copies
        mockMvc.perform(post("/api/books/5/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"borrowerName\":\"Charlie\",\"simulateFailure\":false}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Out of Copies"));
    }

    @Test
    @DisplayName("@Version optimistic locking rejects stale updates in service and returns 409 via REST")
    void optimisticLockConflictWithVersion() throws Exception {
        Book txA = service.loadDetachedBook(3L);
        Book txB = service.loadDetachedBook(3L);
        assertEquals(0L, txA.getVersion());

        txA.setAvailableCopies(1);
        Book committed = service.saveDetachedInNewTx(txA);
        assertEquals(1L, committed.getVersion());

        txB.setAvailableCopies(0);
        assertThrows(ObjectOptimisticLockingFailureException.class,
                () -> service.saveDetachedInNewTx(txB));

        // Also prove stale version via REST PUT /api/books/{id}/stock -> 409 Conflict
        mockMvc.perform(put("/api/books/3/stock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"availableCopies\":5,\"version\":0}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Optimistic Lock Conflict"));
    }
}
