package com.fraud.detection.kafka;

import com.fraud.detection.dto.FraudAlertEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class FraudAlertProducer {

    private final KafkaTemplate<String, FraudAlertEvent> kafkaTemplate;

    @Value("${kafka.topics.alerts}")
    private String alertsTopic;

    public void publishAlert(FraudAlertEvent alert) {
        kafkaTemplate.send(alertsTopic, alert.transactionId(), alert)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish alert for [{}]: {}",
                                alert.transactionId(), ex.getMessage());
                    } else {
                        log.info("Alert published for transaction [{}]",
                                alert.transactionId());
                    }
                });
    }
}
