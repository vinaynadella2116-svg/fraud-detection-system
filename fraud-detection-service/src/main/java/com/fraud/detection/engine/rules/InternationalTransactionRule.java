package com.fraud.detection.engine.rules;

import com.fraud.detection.dto.TransactionEvent;
import com.fraud.detection.engine.FraudRule;
import com.fraud.detection.engine.RuleResult;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class InternationalTransactionRule implements FraudRule {

    @Override
    public RuleResult evaluate(TransactionEvent event) {
        boolean isInternational = event.locationCountry() != null
                && !event.locationCountry().equalsIgnoreCase("US");
        boolean isHighAmount = event.amount() != null
                && event.amount().compareTo(BigDecimal.valueOf(2000)) > 0;

        if (isInternational && isHighAmount) {
            return RuleResult.trigger(getRuleName(), 0.65,
                    String.format("High-value international transaction in %s: $%.2f",
                            event.locationCountry(), event.amount().doubleValue()));
        }
        return RuleResult.pass(getRuleName());
    }

    @Override public String getRuleName() { return "HIGH_VALUE_INTERNATIONAL"; }
    @Override public double getWeight() { return 0.65; }
}
