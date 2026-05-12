package com.fraud.transaction.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {

    @Id
    private String id;

    @Column(nullable = false)
    private String userId;

    @Column(nullable = false)
    private String cardNumber;

    @Column(nullable = false)
    private String maskedCardNumber;

    @Column(nullable = false)
    private BigDecimal amount;

    @Builder.Default
    private String currency = "USD";

    @Column(nullable = false)
    private String merchantId;

    private String merchantCategory;
    private Double locationLat;
    private Double locationLon;
    private String locationCity;
    private String locationCountry;
    private String ipAddress;
    private String deviceFingerprint;

    @Builder.Default
    private String status = "PENDING";

    private BigDecimal riskScore;

    @Builder.Default
    private Boolean isFraudulent = false;

    @Column(nullable = false)
    private Instant timestamp;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
