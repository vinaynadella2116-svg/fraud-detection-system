package com.fraud.transaction.dto;

import com.fraud.transaction.model.Transaction;
import java.math.BigDecimal;
import java.time.Instant;

public record TransactionResponse(
        String id,
        String userId,
        String maskedCardNumber,
        BigDecimal amount,
        String currency,
        String merchantId,
        String status,
        BigDecimal riskScore,
        Boolean isFraudulent,
        Instant timestamp
) {
    public static TransactionResponse from(Transaction t) {
        return new TransactionResponse(
                t.getId(), t.getUserId(), t.getMaskedCardNumber(),
                t.getAmount(), t.getCurrency(), t.getMerchantId(),
                t.getStatus(), t.getRiskScore(), t.getIsFraudulent(),
                t.getTimestamp()
        );
    }
}
