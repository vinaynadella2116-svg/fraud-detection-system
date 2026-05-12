package com.fraud.detection.engine;

import com.fraud.detection.dto.TransactionEvent;

public interface FraudRule {
    RuleResult evaluate(TransactionEvent event);
    String getRuleName();
    double getWeight();
}
