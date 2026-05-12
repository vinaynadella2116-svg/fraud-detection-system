package com.fraud.detection.controller;

import com.fraud.detection.model.FraudAlert;
import com.fraud.detection.repository.FraudAlertRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/fraud")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class FraudController {

    private final FraudAlertRepository alertRepository;

    @GetMapping("/alerts")
    public ResponseEntity<Page<FraudAlert>> getAlerts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status) {
        if (status != null) {
            return ResponseEntity.ok(
                alertRepository.findByStatusOrderByCreatedAtDesc(
                    status, PageRequest.of(page, size)));
        }
        return ResponseEntity.ok(alertRepository.findAll(PageRequest.of(page, size)));
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        long total = alertRepository.count();
        long fraudulent = alertRepository.countByIsFraudulentTrue();
        long open = alertRepository.countByStatus("OPEN");
        return ResponseEntity.ok(Map.of(
            "total", total,
            "fraudulent", fraudulent,
            "open", open,
            "fraudRate", total > 0 ? (double) fraudulent / total : 0
        ));
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Fraud Detection Service is running");
    }
}
