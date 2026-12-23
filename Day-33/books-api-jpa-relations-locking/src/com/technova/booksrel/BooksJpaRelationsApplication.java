package com.technova.booksrel;

import com.technova.booksrel.dto.AuthorWithBooksResponse;
import com.technova.booksrel.dto.BookResponse;
import com.technova.booksrel.dto.BorrowRequest;
import com.technova.booksrel.dto.BorrowResponse;
import com.technova.booksrel.dto.NPlusOneReport;
import com.technova.booksrel.dto.PagedBooksResponse;
import com.technova.booksrel.entity.Book;
import com.technova.booksrel.exception.BorrowProcessingException;
import com.technova.booksrel.repository.BorrowRecordRepository;
import com.technova.booksrel.service.LibraryService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.util.List;

/**
 * Day 33 Demo Runner: Demonstrates Author <-> Book relationships, Pageable pagination & sorting,
 * N+1 vs JOIN FETCH SQL query comparison, transactional borrow commit/rollback, and @Version conflict.
 */
@SpringBootApplication
public class BooksJpaRelationsApplication {

    public static void main(String[] args) {
        System.out.println("====================================================================================");
        System.out.println("  DAY 33: AUTHOR <-> BOOK RELATIONS, PAGINATION, N+1 FIX, TX BORROW & @VERSION");
        System.out.println("====================================================================================\n");

        try (ConfigurableApplicationContext ctx = SpringApplication.run(BooksJpaRelationsApplication.class, args)) {
            LibraryService service = ctx.getBean(LibraryService.class);
            BorrowRecordRepository borrowRepo = ctx.getBean(BorrowRecordRepository.class);

            System.out.println("=== 1. Author <-> Book Bidirectional Relationship (JOIN FETCH) ===");
            List<AuthorWithBooksResponse> authors = service.listAuthorsWithBooks();
            authors.stream().limit(3).forEach(a -> System.out.printf("  %-18s (%s) -> %d book(s): %s%n",
                    a.name(), a.country(), a.books().size(),
                    a.books().stream().map(AuthorWithBooksResponse.BookSummary::title).toList()));

            System.out.println("\n=== 2. Paginated & Sorted Book Listing (page=0, size=3, publishedYear DESC) ===");
            PagedBooksResponse page0 = service.listBooksPaged(
                    PageRequest.of(0, 3, Sort.by(Sort.Direction.DESC, "publishedYear").and(Sort.by("title"))));
            System.out.printf("  Page %d/%d | totalElements=%d | sort=%s%n",
                    page0.page(), page0.totalPages(), page0.totalElements(), page0.sort());
            for (BookResponse b : page0.content()) {
                System.out.printf("    -> #%d | %s (%d) | author=%s | copies=%d%n",
                        b.id(), b.title(), b.publishedYear(), b.authorName(), b.availableCopies());
            }

            System.out.println("\n=== 3. N+1 Query Problem vs. JOIN FETCH Fix ===");
            NPlusOneReport report = service.measureNPlusOneVsFetchJoin();
            System.out.printf("  Naive lazy loading (%d books) : %d SQL statements%n",
                    report.bookCount(), report.nPlusOneSqlStatements());
            System.out.printf("  With JOIN FETCH b.author      : %d SQL statement (%d queries eliminated)%n",
                    report.fetchJoinSqlStatements(), report.queriesSaved());

            System.out.println("\n=== 4. Transactional Borrow: Commit vs. Rollback on Failure ===");
            BookResponse beforeBorrow = service.getBook(1L);
            BorrowResponse ok = service.borrowBook(1L, new BorrowRequest("Karthik", false));
            System.out.printf("  Success commit  -> borrowId=%d | copies %d -> %d | version %d -> %d | borrowRecords=%d%n",
                    ok.borrowRecordId(), beforeBorrow.availableCopies(), ok.remainingCopies(),
                    beforeBorrow.version(), ok.bookVersion(), borrowRepo.count());

            try {
                service.borrowBook(1L, new BorrowRequest("FailingUser", true));
            } catch (BorrowProcessingException ex) {
                BookResponse afterRollback = service.getBook(1L);
                System.out.printf("  Failure rolled back -> Exception='%s' | copies stayed=%d | borrowRecords stayed=%d%n",
                        ex.getClass().getSimpleName(), afterRollback.availableCopies(), borrowRepo.count());
            }

            System.out.println("\n=== 5. @Version Optimistic Locking Conflict Demo ===");
            Book txASnapshot = service.loadDetachedBook(3L);
            Book txBSnapshot = service.loadDetachedBook(3L);
            System.out.printf("  Tx A & Tx B both read Book #%d (%s) at version=%d, copies=%d%n",
                    txASnapshot.getId(), txASnapshot.getTitle(), txASnapshot.getVersion(), txASnapshot.getAvailableCopies());

            txASnapshot.setAvailableCopies(txASnapshot.getAvailableCopies() - 1);
            Book txACommitted = service.saveDetachedInNewTx(txASnapshot);
            System.out.printf("  Tx A commits first -> copies=%d, new version=%d%n",
                    txACommitted.getAvailableCopies(), txACommitted.getVersion());

            txBSnapshot.setAvailableCopies(txBSnapshot.getAvailableCopies() - 1);
            try {
                service.saveDetachedInNewTx(txBSnapshot);
            } catch (ObjectOptimisticLockingFailureException ex) {
                System.out.printf("  Tx B stale write rejected -> %s (expected version=%d was overwritten)%n",
                        ex.getClass().getSimpleName(), txBSnapshot.getVersion());
            }
        }
    }
}
