package com.fisec_sse.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fisec_sse.config.MultipartInputStreamFileResource;
import com.fisec_sse.dto.chat.ChatRequest;
import com.fisec_sse.dto.chat.ChatResponse;
import com.fisec_sse.dto.UploadFileResponse;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Service
public class ChatClientService {

        private final RestTemplate restTemplate = new RestTemplate();
        private final ObjectMapper mapper = new ObjectMapper();

        // 🔹 Persist context_id for session
        private String contextId;

        private final String fastApiChatUrl = "http://10.20.0.66:8004/chat";          // 🔹 Chat endpoint
        private final String fastApiUploadUrl = "http://10.20.0.66:8004/upload-file";

//
//    private final String fastApiChatUrl = "http://192.168.1.34:8004/chat";          // 🔹 Chat endpoint
//    private final String fastApiUploadUrl = "http://192.168.1.34:8004/upload-file";

        /**
         * 🔹 1. Upload file to FastAPI and store contextId
         */
        public UploadFileResponse processFile(MultipartFile file) {
            try {
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.MULTIPART_FORM_DATA);

                MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
                body.add("file", new MultipartInputStreamFileResource(file.getInputStream(), file.getOriginalFilename()));

                HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

                // 🔹 Expect UploadFileResponse here, not ChatResponse
                ResponseEntity<UploadFileResponse> response =
                        restTemplate.exchange(fastApiUploadUrl, HttpMethod.POST, requestEntity, UploadFileResponse.class);

                UploadFileResponse uploadFileResponse = response.getBody();

                // 🔹 Save contextId from UploadFileResponse
                if (uploadFileResponse != null && uploadFileResponse.getContextId() != null) {
                    this.contextId = uploadFileResponse.getContextId();
                }

                return uploadFileResponse;
            } catch (IOException e) {
                throw new RuntimeException("Failed to upload file", e);
            }
        }



     /**
         * 🔹 2. Send prompt (always attaches contextId)
         */
     public ChatResponse sendMessage(ChatRequest chatRequest) {
         try {
             HttpHeaders headers = new HttpHeaders();
             headers.setContentType(MediaType.APPLICATION_JSON);

             Map<String, Object> requestBody = new HashMap<>();
             requestBody.put("prompt", chatRequest.getPrompt());

             if (this.contextId != null && !this.contextId.isEmpty()) {
                 requestBody.put("context_id", this.contextId);
             }

             HttpEntity<String> requestEntity = new HttpEntity<>(
                     mapper.writeValueAsString(requestBody),
                     headers
             );

             ResponseEntity<JsonNode> response = restTemplate.exchange(
                     fastApiChatUrl,
                     HttpMethod.POST,
                     requestEntity,
                     JsonNode.class
             );

//             System.out.println("Raw response: " + response.getBody()); // 🧩 Debug output

             JsonNode responseBody = response.getBody();
             ChatResponse chatResponse = new ChatResponse();

             if (responseBody == null) {
                 chatResponse.setResponse("Empty response from server.");
                 return chatResponse;
             }

             JsonNode dataNode;
             if (responseBody.has("data")) {
                 dataNode = responseBody.get("data");
             } else {
                 dataNode = responseBody; // fallback for flat structure
             }

             if (dataNode.hasNonNull("context_id")) {
                 this.contextId = dataNode.get("context_id").asText();
             }

             String reply = dataNode.hasNonNull("response")
                     ? dataNode.get("response").asText()
                     : "No response received from server.";

             chatResponse.setResponse(reply);
             chatResponse.setContextId(this.contextId);

             return chatResponse;

         } catch (HttpClientErrorException e) {
             throw new RuntimeException("API Error: " + e.getResponseBodyAsString(), e);
         } catch (Exception e) {
             throw new RuntimeException("Failed to process prompt: " + e.getMessage(), e);
         }
     }






}

