package com.fraud.detection.repository;

import com.fraud.detection.model.FraudAlert;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FraudAlertRepository extends JpaRepository<FraudAlert, String> {
    Page<FraudAlert> findByStatusOrderByCreatedAtDesc(String status, Pageable pageable);
    Page<FraudAlert> findByIsFraudulentTrueOrderByCreatedAtDesc(Pageable pageable);
    long countByIsFraudulentTrue();
    long countByStatus(String status);
}
