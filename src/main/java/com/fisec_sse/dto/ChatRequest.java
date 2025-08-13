package com.fisec_sse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatRequest {
    private String session_id;
    private String message;
    private String prompt;

    // Optional: helper method to set prompt automatically from message
    public void preparePrompt() {
        this.prompt = this.message;
    }


}
