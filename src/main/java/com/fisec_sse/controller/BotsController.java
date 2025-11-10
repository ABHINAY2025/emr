package com.fisec_sse.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.ObjectCodec;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fisec_sse.dto.*;
import com.fisec_sse.service.ChatClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.fisec_sse.service.BotService;
import org.springframework.web.multipart.MultipartFile;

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

    private final ObjectMapper mapper = new ObjectMapper();

    @PostMapping("/upload-file")
    public ResponseEntity<UploadFileResponse> uploadFile(@RequestParam("file") MultipartFile file) {
        // 🔹 Call your service to process file and extract rules
        UploadFileResponse response = chatClientService.processFile(file);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/chat")
    public ResponseEntity<Map<String, Object>> chat(@RequestBody ChatRequest chatRequest) {
        // Call service layer
        ChatResponse chatResponse = chatClientService.sendMessage(chatRequest);

        // Build response map
        Map<String, Object> response = new HashMap<>();
        response.put("data", chatResponse);

        return ResponseEntity.ok(response);
    }




    @PostMapping("/send-query")
public ResponseEntity<QueryResponse> sendQuery(@RequestBody QueryRequest queryRequest) {
    QueryResponse response = botService.sendQuery(queryRequest); // returns QueryResponse

    // Check if interpretation is missing or invalid
if (response.getInterpretation() == null ||
        "Interpretation not available".equalsIgnoreCase(response.getInterpretation()) ||
        "Error occurred while processing your query.".equalsIgnoreCase(response.getInterpretation())) {
//        System.out.println("response.getInterpretation() = " + response.getInterpretation());
        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(response);
    }

    return ResponseEntity.ok(response); // HTTP 200
}

}
