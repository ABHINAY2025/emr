package com.fisec_sse.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fisec_sse.dto.ChatRequest;
import com.fisec_sse.dto.ChatResponse;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class ChatClientService {

    private final RestTemplate restTemplate = new RestTemplate();
     private final String fastApiUrl = "http://192.168.1.28:8004/chat"; //28
//    private final String fastApiUrl = "http://10.30.0.20:8004/chat";

    // Accept ChatRequest directly
    public String sendMessage(ChatRequest chatRequest) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<ChatRequest> entity = new HttpEntity<>(chatRequest, headers);

        ResponseEntity<ChatResponse> response = restTemplate.postForEntity(
                fastApiUrl, entity, ChatResponse.class
        );

        ChatResponse chatResponse = response.getBody();

        if (chatResponse == null || chatResponse.getResponse() == null) {
            return "No response";
        }

        Object rawResponse = chatResponse.getResponse();

        try {
            if (rawResponse instanceof String) {
//                System.out.println("Got string: " + rawResponse);
                return (String) rawResponse;
            } else {
                ObjectMapper mapper = new ObjectMapper();
                String json = mapper.writeValueAsString(rawResponse);
//                System.out.println("Got JSON: " + json);
                return json;
            }
        } catch (JsonProcessingException e) {
            e.printStackTrace();
            return "Error serializing response";
        }
    }

}
