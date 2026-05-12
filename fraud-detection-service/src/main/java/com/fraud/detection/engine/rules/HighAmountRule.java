package com.fraud.detection.engine.rules;

import com.fraud.detection.dto.TransactionEvent;
import com.fraud.detection.engine.FraudRule;
import com.fraud.detection.engine.RuleResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class HighAmountRule implements FraudRule {

    @Value("${fraud.rules.high-amount-threshold:5000}")
    private double threshold;

    @Override
    public RuleResult evaluate(TransactionEvent event) {
        if (event.amount() != null &&
                event.amount().compareTo(BigDecimal.valueOf(threshold)) > 0) {
            return RuleResult.trigger(getRuleName(), 0.8,
                    String.format("Amount $%.2f exceeds threshold $%.2f",
                            event.amount().doubleValue(), threshold));
        }
        return RuleResult.pass(getRuleName());
    }

    @Override public String getRuleName() { return "HIGH_AMOUNT"; }
    @Override public double getWeight() { return 0.8; }
}
