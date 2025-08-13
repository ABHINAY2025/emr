package com.fisec_sse.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fisec_sse.dto.ChatRequest;
import com.fisec_sse.dto.QueryRequest;
import com.fisec_sse.dto.QueryResponse;
import com.fisec_sse.service.ChatClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.fisec_sse.service.BotService;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api")
public class BotsController {

    @Autowired
    private ChatClientService chatClientService;

    @Autowired
    private BotService botService;

@RequestMapping("/chat")
public ResponseEntity<Map<String, Object>> chat(@RequestBody ChatRequest chatRequest) {
    // Set prompt from message
    chatRequest.setPrompt(chatRequest.getMessage());

    // Pass ChatRequest directly
    String reply = chatClientService.sendMessage(chatRequest);

    ObjectMapper mapper = new ObjectMapper();
    Map<String, Object> response = new HashMap<>();
    try {
        List<?> parsedList = mapper.readValue(reply, List.class);
        response.put("data", parsedList);
    } catch (JsonProcessingException e) {
        response.put("data", Collections.singletonList(reply));
    }

    return ResponseEntity.ok(response);
}



@PostMapping("/send-query")
public ResponseEntity<QueryResponse> sendQuery(@RequestBody QueryRequest queryRequest) {
    QueryResponse response = botService.sendQuery(queryRequest); // returns QueryResponse

    // Check if interpretation is missing or invalid
if (response.getInterpretation() == null ||
        "Interpretation not available".equalsIgnoreCase(response.getInterpretation()) ||
        "Error occurred while processing your query.".equalsIgnoreCase(response.getInterpretation())) {
        System.out.println("response.getInterpretation() = " + response.getInterpretation());
        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(response);
    }

    return ResponseEntity.ok(response); // HTTP 200
}

}
