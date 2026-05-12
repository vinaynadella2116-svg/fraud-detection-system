package com.fraud.notification.consumer;

import com.fraud.notification.dto.FraudAlertEvent;
import com.fraud.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class FraudAlertConsumer {

    private final NotificationService notificationService;

    @KafkaListener(
            topics = "${kafka.topics.alerts}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(FraudAlertEvent event) {
        log.info("Fraud alert received: {}", event.transactionId());
        try {
            notificationService.processAlert(event);
        } catch (Exception e) {
            log.error("Error processing alert: {}", e.getMessage(), e);
        }
    }
}
