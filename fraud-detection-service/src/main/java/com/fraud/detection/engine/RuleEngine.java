package com.fraud.detection.engine;

import com.fraud.detection.dto.TransactionEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RuleEngine {

    private final List<FraudRule> rules;

    public EvaluationResult evaluate(TransactionEvent event) {
        log.debug("Evaluating {} rules for transaction: {}",
                rules.size(), event.transactionId());

        List<RuleResult> results = rules.stream()
                .map(rule -> {
                    try {
                        return rule.evaluate(event);
                    } catch (Exception e) {
                        log.error("Rule {} failed: {}", rule.getRuleName(), e.getMessage());
                        return RuleResult.pass(rule.getRuleName());
                    }
                })
                .collect(Collectors.toList());

        List<RuleResult> triggered = results.stream()
                .filter(RuleResult::triggered)
                .collect(Collectors.toList());

        double ruleScore = triggered.isEmpty() ? 0.0 :
                triggered.stream().mapToDouble(RuleResult::score).average().orElse(0.0);

        log.info("Transaction [{}]: {}/{} rules triggered, score={}",
                event.transactionId(), triggered.size(), rules.size(), ruleScore);

        return new EvaluationResult(triggered, ruleScore);
    }

    public record EvaluationResult(
            List<RuleResult> triggeredRules,
            double ruleScore
    ) {}
}
