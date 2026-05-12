package com.fraud.detection.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

public record MlPredictionRequest(
        BigDecimal amount,
        @JsonProperty("hour_of_day") int hourOfDay,
        @JsonProperty("day_of_week") int dayOfWeek,
        @JsonProperty("txn_count_1h") int txnCount1h,
        @JsonProperty("txn_count_24h") int txnCount24h,
        @JsonProperty("is_international") int isInternational,
        @JsonProperty("is_new_device") int isNewDevice,
        @JsonProperty("distance_from_home_km") double distanceFromHomeKm,
        @JsonProperty("merchant_risk_score") double merchantRiskScore,
        @JsonProperty("card_age_days") int cardAgeDays
) {}
