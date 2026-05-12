package com.fraud.notification.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record FraudAlertEvent(
        String transactionId,
        String userId,
        BigDecimal amount,
        double ruleScore,
        double mlScore,
        double finalRiskScore,
        boolean isFraudulent,
        List<String> violations,
        Instant detectedAt
) {}
