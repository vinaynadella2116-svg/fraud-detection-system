package com.fraud.detection.consumer;

import com.fraud.detection.dto.TransactionEvent;
import com.fraud.detection.service.FraudDetectionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class TransactionConsumer {

    private final FraudDetectionService fraudDetectionService;

    @KafkaListener(
            topics = "${kafka.topics.transactions}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(TransactionEvent event) {
        log.info("Consumed transaction event: {}", event.transactionId());
        try {
            fraudDetectionService.processTransaction(event);
        } catch (Exception e) {
            log.error("Error processing transaction [{}]: {}",
                    event.transactionId(), e.getMessage(), e);
        }
    }
}
