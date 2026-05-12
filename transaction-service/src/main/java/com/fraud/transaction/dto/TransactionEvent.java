package com.fraud.transaction.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionEvent(
        String transactionId,
        String userId,
        String maskedCardNumber,
        BigDecimal amount,
        String currency,
        String merchantId,
        String merchantCategory,
        Double locationLat,
        Double locationLon,
        String locationCity,
        String locationCountry,
        String ipAddress,
        String deviceFingerprint,
        Instant timestamp
) {}
