package com.fisec_sse.dto.chat;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for handling chat requests after uploading a file.
 * First, call /upload-file (returns message + context_id).
 * Then, use this DTO to interact with /chat using context_id + message.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatRequest {

    @JsonProperty("prompt")   // when sending to external API
    @JsonAlias("message")     // when receiving from frontend
    private String prompt;

    @JsonProperty("context_id")
    private String contextId;
}
