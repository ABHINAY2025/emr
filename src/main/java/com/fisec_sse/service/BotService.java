package com.fisec_sse.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fisec_sse.dto.QueryRequest;
import com.fisec_sse.dto.QueryResponse;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class BotService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public BotService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public QueryResponse sendQuery(QueryRequest request) {
        String url = "http://10.30.0.20:8001/process-query";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<QueryRequest> entity = new HttpEntity<>(request, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            String responseBody = response.getBody();

//            System.out.println("Raw response: " + responseBody); // Debug

            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode resultNode = root.path("result");
            JsonNode interpretationNode = resultNode.path("interpretation");

            if (interpretationNode.isMissingNode() || interpretationNode.isNull()) {
//                System.out.println("interpretation field is missing or null");
                return new QueryResponse("unknown", "Interpretation not available");
            }

            String interpretation = interpretationNode.asText();
//            System.out.println("Final interpretation: " + interpretation);

            QueryResponse queryResponse = new QueryResponse();
            queryResponse.setInterpretation(interpretation);
            return queryResponse;

        } catch (Exception e) {
//            System.err.println("Exception: " + e.getMessage());
            QueryResponse errorResponse = new QueryResponse();
            errorResponse.setInterpretation("Error occurred while processing your query.");
            return errorResponse;
        }
    }


}
