package com.example.library.repository;

import com.example.library.entity.BorrowRecord;
import com.example.library.entity.BorrowStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {
    List<BorrowRecord> findAllByOrderByCreatedAtDesc();
    List<BorrowRecord> findByUserIdOrderByCreatedAtDesc(Long userId);
    long countByStatus(BorrowStatus status);
    boolean existsByUserIdAndStatus(Long userId, BorrowStatus status);
    boolean existsByBookIdAndStatus(Long bookId, BorrowStatus status);
    boolean existsByUserIdAndBookIdAndStatus(Long userId, Long bookId, BorrowStatus status);
}
