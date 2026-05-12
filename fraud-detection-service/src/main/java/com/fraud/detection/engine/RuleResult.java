package com.fraud.detection.engine;

public record RuleResult(
        String ruleName,
        boolean triggered,
        double score,
        String description
) {
    public static RuleResult pass(String ruleName) {
        return new RuleResult(ruleName, false, 0.0, "");
    }

    public static RuleResult trigger(String ruleName, double score, String description) {
        return new RuleResult(ruleName, true, score, description);
    }
}
