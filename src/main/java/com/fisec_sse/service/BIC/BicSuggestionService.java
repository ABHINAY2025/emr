package com.fisec_sse.service.BIC;

import com.fisec_sse.dto.maker.BicSuggestResponse;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class BicSuggestionService {

    private final RestTemplate restTemplate = new RestTemplate();

    private static final String SUGGEST_URL =
            "http://10.30.0.104:8000/suggest-bic";

    public BicSuggestResponse getSuggestion(String bic,
                                            String reason,
                                            String address) {

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("bic", bic);
        requestBody.put("reason", reason);
        requestBody.put("address", address);
        requestBody.put("k", 1);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity =
                new HttpEntity<>(requestBody, headers);

        ResponseEntity<BicSuggestResponse> response =
                restTemplate.exchange(
                        SUGGEST_URL,
                        HttpMethod.POST,
                        entity,
                        BicSuggestResponse.class
                );

        return response.getBody();
    }
}