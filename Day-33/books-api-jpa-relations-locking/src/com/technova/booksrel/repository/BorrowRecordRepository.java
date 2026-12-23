package com.technova.booksrel.repository;

import com.technova.booksrel.entity.BorrowRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {

    List<BorrowRecord> findByBookIdOrderByIdAsc(Long bookId);
}
