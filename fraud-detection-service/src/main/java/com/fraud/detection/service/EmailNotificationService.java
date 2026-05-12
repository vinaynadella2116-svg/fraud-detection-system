package com.fraud.detection.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import jakarta.mail.internet.MimeMessage;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailNotificationService {

    private final JavaMailSender mailSender;

    @Value("${email.from}")
    private String fromEmail;

    public void sendFraudAlertEmail(String userEmail, String transactionId,
                                     BigDecimal amount, double riskScore) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(userEmail);
            helper.setSubject("FRAUD ALERT - Suspicious Transaction Detected");

            String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

            String riskPercent = String.format("%.1f", riskScore * 100);

            String html = "<div style='font-family:Arial,sans-serif;max-width:600px;margin:0 auto;'>"
                + "<div style='background:#EF4444;padding:20px;text-align:center;'>"
                + "<h1 style='color:white;margin:0;'>FRAUD ALERT</h1>"
                + "<p style='color:white;'>FraudShield Security System</p>"
                + "</div>"
                + "<div style='padding:30px;background:#f9f9f9;'>"
                + "<h2 style='color:#333;'>Suspicious Transaction Detected</h2>"
                + "<p>Dear Customer,</p>"
                + "<p>We detected a suspicious transaction on your account.</p>"
                + "<table style='width:100%;border-collapse:collapse;background:white;border-radius:8px;'>"
                + "<tr><td style='padding:12px;color:#666;font-weight:bold;'>Transaction ID</td>"
                + "<td style='padding:12px;font-family:monospace;'>" + transactionId + "</td></tr>"
                + "<tr style='background:#f9f9f9;'><td style='padding:12px;color:#666;font-weight:bold;'>Amount</td>"
                + "<td style='padding:12px;font-weight:bold;'>$" + amount + "</td></tr>"
                + "<tr><td style='padding:12px;color:#666;font-weight:bold;'>Risk Score</td>"
                + "<td style='padding:12px;color:#EF4444;font-weight:bold;'>" + riskPercent + " out of 100</td></tr>"
                + "<tr style='background:#f9f9f9;'><td style='padding:12px;color:#666;font-weight:bold;'>Date and Time</td>"
                + "<td style='padding:12px;'>" + timestamp + "</td></tr>"
                + "<tr><td style='padding:12px;color:#666;font-weight:bold;'>Status</td>"
                + "<td style='padding:12px;'><span style='background:#EF4444;color:white;padding:4px 8px;border-radius:4px;'>FLAGGED FOR REVIEW</span></td></tr>"
                + "</table>"
                + "<div style='background:#FEF2F2;border:1px solid #EF4444;border-radius:8px;padding:15px;margin:20px 0;'>"
                + "<p style='color:#EF4444;margin:0;font-weight:bold;'>If you did NOT make this transaction:</p>"
                + "<p style='color:#666;'>Contact us immediately at support@fraudshield.io</p>"
                + "</div>"
                + "<p style='color:#999;font-size:12px;'>This is an automated security alert from FraudShield.</p>"
                + "</div>"
                + "<div style='background:#1e293b;padding:15px;text-align:center;'>"
                + "<p style='color:#94a3b8;margin:0;font-size:12px;'>FraudShield Security System 2026</p>"
                + "</div></div>";

            helper.setText(html, true);
            mailSender.send(message);
            log.warn("✅ Fraud alert email sent successfully to: {}", userEmail);

        } catch (Exception e) {
            log.error("❌ Failed to send email to {}: {} - {}", userEmail,
                    e.getClass().getSimpleName(), e.getMessage());
        }
    }
}
