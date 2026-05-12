package com.fraud.transaction.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record TransactionRequest(
        @NotBlank String cardNumber,
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        @NotBlank String currency,
        @NotBlank String merchantId,
        String merchantCategory,
        Double locationLat,
        Double locationLon,
        String locationCity,
        String locationCountry,
        String ipAddress,
        String deviceFingerprint
) {}
