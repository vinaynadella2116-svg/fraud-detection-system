package com.fraud.notification.service;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SmsService {

    @Value("${twilio.account-sid}")
    private String accountSid;

    @Value("${twilio.auth-token}")
    private String authToken;

    @Value("${twilio.from-number}")
    private String fromNumber;

    @Value("${twilio.to-number}")
    private String toNumber;

    @PostConstruct
    public void init() {
        Twilio.init(accountSid, authToken);
        log.info("Twilio SMS service initialized");
    }

    public void sendFraudAlert(String transactionId, double amount, double riskScore) {
        try {
            String body = String.format(
                "🚨 FRAUD ALERT!\n" +
                "Transaction: %s\n" +
                "Amount: $%.2f\n" +
                "Risk Score: %.1f%%\n" +
                "Action: Transaction flagged for review.\n" +
                "FraudShield Security System",
                transactionId.substring(0, 8) + "...",
                amount,
                riskScore * 100
            );

            Message message = Message.creator(
                    new PhoneNumber(toNumber),
                    new PhoneNumber(fromNumber),
                    body
            ).create();

            log.info("SMS sent! SID: {}", message.getSid());
        } catch (Exception e) {
            log.error("Failed to send SMS: {}", e.getMessage(), e);
        }
    }
}
