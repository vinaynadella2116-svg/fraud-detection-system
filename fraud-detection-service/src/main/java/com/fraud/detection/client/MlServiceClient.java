package com.fraud.detection.client;

import com.fraud.detection.dto.MlPredictionRequest;
import com.fraud.detection.dto.MlPredictionResponse;
import com.fraud.detection.dto.TransactionEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.ZoneOffset;

@Component
@Slf4j
public class MlServiceClient {

    private final RestTemplate restTemplate;
    private final String mlServiceUrl;

    public MlServiceClient(@Value("${ml.service.url}") String mlServiceUrl) {
        this.restTemplate = new RestTemplate();
        this.mlServiceUrl = mlServiceUrl;
    }

    public double predict(TransactionEvent event) {
        try {
            int hour = event.timestamp() != null ?
                    event.timestamp().atZone(ZoneOffset.UTC).getHour() : 12;
            int dow = event.timestamp() != null ?
                    event.timestamp().atZone(ZoneOffset.UTC).getDayOfWeek().getValue() : 1;

            MlPredictionRequest request = new MlPredictionRequest(
                    event.amount(), hour, dow,
                    1, 1,
                    isInternational(event.locationCountry()) ? 1 : 0,
                    0, 50.0, 0.3, 365
            );

            MlPredictionResponse response = restTemplate.postForObject(
                    mlServiceUrl + "/predict",
                    request,
                    MlPredictionResponse.class
            );

            if (response != null) {
                log.debug("ML score for [{}]: {}", event.transactionId(),
                        response.fraudProbability());
                return response.fraudProbability();
            }
        } catch (Exception e) {
            log.warn("ML service unavailable, using default score: {}", e.getMessage());
        }
        return 0.5;
    }

    private boolean isInternational(String country) {
        return country != null && !country.equalsIgnoreCase("US");
    }
}
