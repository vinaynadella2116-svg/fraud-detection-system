package com.fraud.transaction.service;

import com.fraud.transaction.dto.TransactionRequest;
import com.fraud.transaction.dto.TransactionResponse;
import com.fraud.transaction.kafka.TransactionProducer;
import com.fraud.transaction.model.Transaction;
import com.fraud.transaction.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final TransactionProducer transactionProducer;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final int MAX_TXN_PER_MINUTE = 5;

    public TransactionResponse createTransaction(TransactionRequest request, String userId) {
        enforceVelocityLimit(request.cardNumber(), userId);

        Transaction transaction = Transaction.builder()
                .id(UUID.randomUUID().toString())
                .userId(userId)
                .cardNumber(request.cardNumber())
                .maskedCardNumber(maskCard(request.cardNumber()))
                .amount(request.amount())
                .currency(request.currency())
                .merchantId(request.merchantId())
                .merchantCategory(request.merchantCategory())
                .locationLat(request.locationLat())
                .locationLon(request.locationLon())
                .locationCity(request.locationCity())
                .locationCountry(request.locationCountry())
                .ipAddress(request.ipAddress())
                .deviceFingerprint(request.deviceFingerprint())
                .status("PENDING")
                .timestamp(Instant.now())
                .build();

        Transaction saved = transactionRepository.save(transaction);
        transactionProducer.publishTransaction(saved);

        log.info("Transaction [{}] created for user [{}]", saved.getId(), userId);
        return TransactionResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getTransactions(String userId, Pageable pageable) {
        return transactionRepository
                .findByUserIdOrderByTimestampDesc(userId, pageable)
                .map(TransactionResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getFraudulentTransactions(Pageable pageable) {
        return transactionRepository.findAllFraudulent(pageable)
                .map(TransactionResponse::from);
    }

    private void enforceVelocityLimit(String cardNumber, String userId) {
        String key = "rate:card:" + maskCard(cardNumber);
        try {
            Long count = redisTemplate.opsForValue().increment(key);
            if (count != null && count == 1) {
                redisTemplate.expire(key, Duration.ofMinutes(1));
            }
            if (count != null && count > MAX_TXN_PER_MINUTE) {
                throw new RuntimeException("Rate limit exceeded for card");
            }
        } catch (RuntimeException e) {
            if (e.getMessage().contains("Rate limit")) throw e;
            log.warn("Redis unavailable for rate limiting, proceeding: {}", e.getMessage());
        }
    }

    private String maskCard(String cardNumber) {
        String clean = cardNumber.replaceAll("[^0-9]", "");
        if (clean.length() < 4) return "****";
        return "****-****-****-" + clean.substring(clean.length() - 4);
    }
}
