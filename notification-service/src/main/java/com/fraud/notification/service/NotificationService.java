package com.fraud.notification.service;

import com.fraud.notification.dto.FraudAlertEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final SmsService smsService;

    public void processAlert(FraudAlertEvent event) {
        if (!event.isFraudulent()) {
            log.debug("Not fraudulent, skipping: {}", event.transactionId());
            return;
        }
        double amount = event.amount() != null ? event.amount().doubleValue() : 0.0;
        smsService.sendFraudAlert(event.transactionId(), amount, event.finalRiskScore());
        log.info("Fraud SMS sent for transaction: {}", event.transactionId());
    }
}
