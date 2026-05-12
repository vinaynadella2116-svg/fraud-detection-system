package com.fraud.detection.service;

import com.fraud.detection.client.MlServiceClient;
import com.fraud.detection.dto.FraudAlertEvent;
import com.fraud.detection.dto.TransactionEvent;
import com.fraud.detection.engine.RuleEngine;
import com.fraud.detection.kafka.FraudAlertProducer;
import com.fraud.detection.model.FraudAlert;
import com.fraud.detection.repository.FraudAlertRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class FraudDetectionService {

    private final RuleEngine ruleEngine;
    private final MlServiceClient mlServiceClient;
    private final FraudAlertRepository alertRepository;
    private final FraudAlertProducer alertProducer;
    private final ObjectMapper objectMapper;
    private final EmailNotificationService emailNotificationService;
    private final JdbcTemplate jdbcTemplate;

    @Value("${fraud.rules.fraud-score-threshold:0.35}")
    private double fraudThreshold;

    @Transactional
    public void processTransaction(TransactionEvent event) {
        log.info("Processing transaction: {}", event.transactionId());

        RuleEngine.EvaluationResult ruleResult = ruleEngine.evaluate(event);
        double mlScore = mlServiceClient.predict(event);
        double finalScore = (ruleResult.ruleScore() * 0.8) + (mlScore * 0.2);
        finalScore = Math.min(1.0, Math.max(0.0, finalScore));
        boolean isFraudulent = finalScore >= fraudThreshold;

        List<String> violations = ruleResult.triggeredRules().stream()
                .map(r -> r.ruleName() + ": " + r.description())
                .collect(Collectors.toList());

        String violationsJson;
        try {
            violationsJson = objectMapper.writeValueAsString(violations);
        } catch (Exception e) {
            violationsJson = "[]";
        }

        FraudAlert alert = FraudAlert.builder()
                .id(UUID.randomUUID().toString())
                .transactionId(event.transactionId())
                .ruleViolations(violationsJson)
                .ruleScore(BigDecimal.valueOf(ruleResult.ruleScore())
                        .setScale(4, RoundingMode.HALF_UP))
                .mlScore(BigDecimal.valueOf(mlScore)
                        .setScale(4, RoundingMode.HALF_UP))
                .finalRiskScore(BigDecimal.valueOf(finalScore)
                        .setScale(4, RoundingMode.HALF_UP))
                .isFraudulent(isFraudulent)
                .status(isFraudulent ? "OPEN" : "CLOSED")
                .build();

        alertRepository.save(alert);

        if (isFraudulent) {
            log.warn("FRAUD DETECTED: transaction={} score={} userId={}",
                    event.transactionId(), finalScore, event.userId());

            sendEmailAlert(event.userId(), event.transactionId(),
                    event.amount(), finalScore);

            FraudAlertEvent alertEvent = new FraudAlertEvent(
                    event.transactionId(), event.userId(),
                    event.amount(), ruleResult.ruleScore(),
                    mlScore, finalScore, true, violations, Instant.now());
            alertProducer.publishAlert(alertEvent);
        }

        log.info("Transaction [{}] evaluated: score={} fraud={}",
                event.transactionId(), finalScore, isFraudulent);
    }

    private void sendEmailAlert(String userId, String transactionId,
                                 BigDecimal amount, double riskScore) {
        log.warn(">>> sendEmailAlert called for userId: {}", userId);
        try {
            List<String> emails = jdbcTemplate.queryForList(
                    "SELECT email FROM users WHERE id = ?",
                    String.class,
                    userId
            );
            log.warn(">>> Found {} email(s) for userId: {}", emails.size(), userId);

            if (!emails.isEmpty()) {
                String email = emails.get(0);
                log.warn(">>> Sending fraud email to: {}", email);
                emailNotificationService.sendFraudAlertEmail(
                        email, transactionId, amount, riskScore);
            } else {
                log.warn(">>> No email found for userId: {}", userId);
            }
        } catch (Exception e) {
            log.error(">>> Email alert failed: {} - {}", e.getClass().getSimpleName(), e.getMessage(), e);
        }
    }
}
