package com.fraud.transaction.kafka;

import com.fraud.transaction.dto.TransactionEvent;
import com.fraud.transaction.model.Transaction;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class TransactionProducer {

    private final KafkaTemplate<String, TransactionEvent> kafkaTemplate;

    @Value("${kafka.topics.transactions}")
    private String transactionsTopic;

    public void publishTransaction(Transaction transaction) {
        TransactionEvent event = new TransactionEvent(
                transaction.getId(),
                transaction.getUserId(),
                transaction.getMaskedCardNumber(),
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getMerchantId(),
                transaction.getMerchantCategory(),
                transaction.getLocationLat(),
                transaction.getLocationLon(),
                transaction.getLocationCity(),
                transaction.getLocationCountry(),
                transaction.getIpAddress(),
                transaction.getDeviceFingerprint(),
                transaction.getTimestamp()
        );

        kafkaTemplate.send(transactionsTopic, transaction.getId(), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish transaction [{}]: {}",
                                transaction.getId(), ex.getMessage());
                    } else {
                        log.info("Transaction [{}] published → partition [{}] offset [{}]",
                                transaction.getId(),
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    }
                });
    }
}
