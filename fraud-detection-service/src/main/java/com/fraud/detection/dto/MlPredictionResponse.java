package com.fraud.detection.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record MlPredictionResponse(
        @JsonProperty("fraud_probability") double fraudProbability,
        @JsonProperty("is_fraud_predicted") boolean isFraudPredicted,
        String confidence
) {}
