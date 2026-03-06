package com.fisec_sse.service.fraud;

import com.fisec_sse.dto.fraud.FraudDetectionResponse;
import com.fisec_sse.entity.GoldLayer1;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

@Service
public class FraudDetectionService {

    private final RestTemplate restTemplate = new RestTemplate();

    private static final String FRAUD_URL =
            "http://10.30.0.104:8005/detect-fraud";

    public FraudDetectionResponse detectFraud(GoldLayer1 txn) {

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<GoldLayer1> request =
                new HttpEntity<>(txn, headers);

        ResponseEntity<FraudDetectionResponse> response =
                restTemplate.exchange(
                        FRAUD_URL,
                        HttpMethod.POST,
                        request,
                        FraudDetectionResponse.class
                );

        return response.getBody();
    }
}