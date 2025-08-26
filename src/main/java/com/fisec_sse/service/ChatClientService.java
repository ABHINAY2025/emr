package com.fisec_sse.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fisec_sse.config.MultipartInputStreamFileResource;
import com.fisec_sse.dto.ChatRequest;
import com.fisec_sse.dto.ChatResponse;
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

        private final String fastApiChatUrl = "http://10.30.0.20:8004/chat";          // 🔹 Chat endpoint
        private final String fastApiUploadUrl = "http://10.30.0.20:8004/upload-file";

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
             requestBody.put("prompt", chatRequest.getPrompt());  // 🔥 use "prompt"

             if (this.contextId != null && !this.contextId.isEmpty()) {
                 requestBody.put("context_id", this.contextId);
             }

             HttpEntity<String> requestEntity = new HttpEntity<>(
                     mapper.writeValueAsString(requestBody),
                     headers
             );

             ResponseEntity<ChatResponse> response = restTemplate.exchange(
                     fastApiChatUrl,
                     HttpMethod.POST,
                     requestEntity,
                     ChatResponse.class
             );

             return response.getBody() != null ? response.getBody() : new ChatResponse();

         } catch (HttpClientErrorException e) {
             throw new RuntimeException("API Error: " + e.getResponseBodyAsString(), e);
         } catch (Exception e) {
             throw new RuntimeException("Failed to process prompt: " + e.getMessage(), e);
         }
     }




}

