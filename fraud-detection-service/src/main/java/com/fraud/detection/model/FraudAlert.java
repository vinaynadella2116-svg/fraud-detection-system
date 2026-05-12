package com.fraud.detection.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "fraud_alerts")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FraudAlert {

    @Id
    private String id;

    @Column(nullable = false)
    private String transactionId;

    @Column(columnDefinition = "text")
    private String ruleViolations;

    private BigDecimal ruleScore;
    private BigDecimal mlScore;

    @Column(nullable = false)
    private BigDecimal finalRiskScore;

    @Column(nullable = false)
    private Boolean isFraudulent;

    @Builder.Default
    private String status = "OPEN";

    private String resolvedBy;
    private LocalDateTime resolvedAt;
    private String notes;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
