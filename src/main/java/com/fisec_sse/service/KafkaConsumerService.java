package com.fisec_sse.service;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fisec_sse.dto.ApiResponseDto;
import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.repository.GoldLayer1Repo;
import com.fisec_sse.repository.Gold_Repository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;


@Service
public class KafkaConsumerService {

    private final ObjectMapper objectMapper;

    @Autowired
    private Gold_Repository goldRepository;

    @Autowired
    private GoldLayer1Repo goldLayer1Repo;

    @Autowired
    private FinancialForecastService financialForecastService;

    private RestTemplate restTemplate = new RestTemplate();

    private final String OVER_VIEW = "http://10.30.0.21:8089/api/overviews";

    public KafkaConsumerService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }


    @KafkaListener(topics = "gold", groupId = "my-consumer-group")
    public void consumeBatchJson(String message) {
        long start = System.currentTimeMillis();

        try {
            // ✅ Deserialize JSON array into List<GoldLayer1>
            List<GoldLayer1> goldLayers = objectMapper.readValue(
                    message,
                    objectMapper.getTypeFactory().constructCollectionType(List.class, GoldLayer1.class)
            );

            if (!goldLayers.isEmpty()) {
                // ✅ Bulk insert into DB
                goldLayer1Repo.saveAll(goldLayers);
//                System.out.printf("✅ Inserted %d records into DB.%n", goldLayers.size());
                Map<String, Object> apiResponseDto = financialForecastService.summarizeAllFromDb();

                // ✅ Summarize data
//                ApiResponseDto apiResponseDto = financialForecastService.summarize(goldLayers);

                // ✅ Prepare HTTP request
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(apiResponseDto, headers);

                // ✅ Send data to overview service
                try {
                    ResponseEntity<String> response = restTemplate.exchange(
                            OVER_VIEW,
                            HttpMethod.POST,
                            requestEntity,
                            String.class
                    );

                    if (response.getStatusCode().is2xxSuccessful()) {
//                        System.out.println("✅ Summary sent successfully. Response: " + response.getBody());
                    } else {
//                        System.err.println("⚠️ Failed to send summary. HTTP Status: " + response.getStatusCode());
                    }
                } catch (RestClientException restEx) {
//                    System.err.println("❌ REST call to overview service failed:");
                    restEx.printStackTrace();
                    // Optionally: add retry logic or store for later retry
                }

                long duration = System.currentTimeMillis() - start;
//                System.out.printf("✅ Processed and saved %d records in %d ms at %s%n",
                        goldLayers.size(), duration, LocalDateTime.now());
            } else {
//                System.out.println("⚠️ Received an empty batch.");
            }

        } catch (JsonProcessingException jsonEx) {
//            System.err.println("❌ Failed to deserialize JSON message:");
            jsonEx.printStackTrace();
        } catch (Exception e) {
//            System.err.println("❌ Unexpected error during batch processing:");
            e.printStackTrace();
        }
    }

}
