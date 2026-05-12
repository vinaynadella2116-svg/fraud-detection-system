package com.fraud.detection.engine.rules;

import com.fraud.detection.dto.TransactionEvent;
import com.fraud.detection.engine.FraudRule;
import com.fraud.detection.engine.RuleResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@RequiredArgsConstructor
@Slf4j
public class RapidTransactionRule implements FraudRule {

    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${fraud.rules.max-transactions-per-minute:5}")
    private int maxPerMinute;

    @Override
    public RuleResult evaluate(TransactionEvent event) {
        try {
            String key = "fraud:velocity:" + event.maskedCardNumber();
            Long count = redisTemplate.opsForValue().increment(key);
            if (count != null && count == 1) {
                redisTemplate.expire(key, Duration.ofMinutes(1));
            }
            if (count != null && count > maxPerMinute) {
                return RuleResult.trigger(getRuleName(), 0.9,
                        String.format("%d transactions in 1 minute (max %d)",
                                count, maxPerMinute));
            }
        } catch (Exception e) {
            log.warn("Redis unavailable for velocity check: {}", e.getMessage());
        }
        return RuleResult.pass(getRuleName());
    }

    @Override public String getRuleName() { return "RAPID_TRANSACTIONS"; }
    @Override public double getWeight() { return 0.9; }
}
