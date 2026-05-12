package com.fraud.transaction.repository;

import com.fraud.transaction.model.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, String> {

    Page<Transaction> findByUserIdOrderByTimestampDesc(String userId, Pageable pageable);

    Page<Transaction> findByStatusOrderByTimestampDesc(String status, Pageable pageable);

    List<Transaction> findByMaskedCardNumberAndTimestampAfterOrderByTimestampDesc(
            String maskedCard, Instant after);

    @Query("SELECT t FROM Transaction t WHERE t.isFraudulent = true ORDER BY t.timestamp DESC")
    Page<Transaction> findAllFraudulent(Pageable pageable);

    long countByUserIdAndTimestampAfter(String userId, Instant after);
}
