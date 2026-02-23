package com.fisec_sse.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.entity.TransactionStatus;
import com.fisec_sse.entity.ValidationErrorCode;
import com.fisec_sse.exception.ValidationException;
import com.fisec_sse.repository.GoldLayer1Repo;

import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class KafkaConsumerService {

    private final ObjectMapper objectMapper;

    @Autowired
    private PaymentValidationService validationService;

    @Autowired
    private GoldLayer1Repo goldLayer1Repo;

    @Autowired
    private FinancialForecastService financialForecastService;

    private final RestTemplate restTemplate = new RestTemplate();
    private final String OVER_VIEW = "http://10.30.0.21:8089/api/overviews";

    public KafkaConsumerService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    // ===================================================
    // 🔥 KAFKA CONSUMER (REAL-TIME + TRANSACTIONAL)
    // ===================================================

    @Transactional
    @KafkaListener(topics = "gold", groupId = "my-consumer-group")
    public void consumeBatchJson(String message) {

        long start = System.currentTimeMillis();

        try {

            List<GoldLayer1> goldLayers = objectMapper.readValue(
                    message,
                    objectMapper.getTypeFactory()
                            .constructCollectionType(List.class, GoldLayer1.class)
            );

            if (goldLayers == null || goldLayers.isEmpty()) {
                return;
            }

            for (GoldLayer1 record : goldLayers) {

                try {
                    // 🔥 Validate
                    validationService.validateCreditTransfer(record);

                    // ✅ If validation successful
                    record.setStatus(TransactionStatus.VALIDATED);
                    record.setErrorReason(ValidationErrorCode.VALID);

                } catch (ValidationException vex) {

                    record.setStatus(TransactionStatus.REJECTED);
                    record.setErrorReason(vex.getErrorCode());

                } catch (Exception ex) {

                    record.setStatus(TransactionStatus.REJECTED);
                    record.setErrorReason(ValidationErrorCode.AMOUNT_INVALID);
                }
            }

            // ✅ SINGLE BATCH SAVE (Atomic because @Transactional)
            goldLayer1Repo.saveAll(goldLayers);

            // Optional: summarize only validated
            Map<String, Object> apiResponseDto =
                    financialForecastService.summarizeOnlyValidated();

            sendToOverview(apiResponseDto);

            long duration = System.currentTimeMillis() - start;

            System.out.printf(
                    "✅ Processed %d records in %d ms at %s%n",
                    goldLayers.size(),
                    duration,
                    LocalDateTime.now()
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===================================================
    // 🔥 REST CALL
    // ===================================================

    private void sendToOverview(Map<String, Object> apiResponseDto) {

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> requestEntity =
                new HttpEntity<>(apiResponseDto, headers);

        try {
            ResponseEntity<String> response =
                    restTemplate.exchange(
                            OVER_VIEW,
                            HttpMethod.POST,
                            requestEntity,
                            String.class
                    );

            if (!response.getStatusCode().is2xxSuccessful()) {
                System.err.println("⚠️ Overview API response not successful.");
            }

        } catch (RestClientException ex) {
            System.err.println("⚠️ Failed to send data to overview service.");
        }
    }
}