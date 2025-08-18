package com.fisec_sse.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fisec_sse.dto.QueryRequest;
import com.fisec_sse.dto.QueryResponse;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BotService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public BotService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
        this.objectMapper = new ObjectMapper(); // Moved to constructor for consistency
    }

    public QueryResponse sendQuery(QueryRequest request) {
        String url = "http://10.30.0.20:8001/process-query";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<QueryRequest> entity = new HttpEntity<>(request, headers);

try {
    ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
    String responseBody = response.getBody();

    if (responseBody == null || responseBody.isEmpty()) {
        return QueryResponse.vectorResponse("Empty response from bot service.");
    }

    JsonNode root = objectMapper.readTree(responseBody);
    String dbType = root.hasNonNull("db_type") ? root.get("db_type").asText() : "unknown";

    // ✅ Vector-specific response
    if ("Vector".equalsIgnoreCase(dbType)) {
        JsonNode resultNode = root.path("result");

        if (!resultNode.hasNonNull("interpretation") ||
                "Interpretation not available".equalsIgnoreCase(resultNode.get("interpretation").asText())) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Interpretation not available");
        }

        String interpretation = resultNode.get("interpretation").asText();

        // ✅ Extract full_transactions array
        List<Object> fullTransactions = new ArrayList<>();
        if (resultNode.has("full_transactions") && resultNode.get("full_transactions").isArray()) {
            fullTransactions = objectMapper.convertValue(
                    resultNode.get("full_transactions"),
                    new TypeReference<List<Object>>() {}
            );
        }

        // ✅ Return interpretation + full_transactions
        Map<String, Object> vectorResponse = new HashMap<>();
        vectorResponse.put("type", "Vector");
        vectorResponse.put("interpretation", interpretation);
        vectorResponse.put("full_transactions", fullTransactions);

        return QueryResponse.vectorResponse(interpretation, fullTransactions);
    }

    // ✅ Generic-specific response
    if ("Generic".equalsIgnoreCase(dbType)) {
        if (!root.hasNonNull("interpretation") || 
            "Interpretation not available".equalsIgnoreCase(root.get("interpretation").asText())) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Interpretation not available");
        }

        String interpretation = root.get("interpretation").asText();
        String content = root.hasNonNull("result") ? root.get("result").asText() : "";

        Map<String, Object> genericResponse = new HashMap<>();
        genericResponse.put("type", "Generic");
        genericResponse.put("message", interpretation);
        genericResponse.put("content", content);

        return QueryResponse.genericResponse(interpretation, content);
    }

    // ✅ For SQL and other dbTypes
    String interpretation = root.hasNonNull("interpretation")
            ? root.get("interpretation").asText()
            : "Interpretation not available";

    if ("Interpretation not available".equalsIgnoreCase(interpretation)) {
        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Interpretation not available");
    }

    Object result = root.has("result")
            ? objectMapper.convertValue(root.get("result"), Object.class)
            : null;

    return QueryResponse.dbResponse(dbType, result, interpretation);

} catch (Exception e) {
    System.err.println("Exception during bot service call: " + e.getMessage());
    return QueryResponse.vectorResponse("Error occurred while processing your query.");
}
    }
}
