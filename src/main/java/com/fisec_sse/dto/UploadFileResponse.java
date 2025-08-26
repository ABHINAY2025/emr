package com.fisec_sse.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UploadFileResponse  {
    private String message;          // e.g. "Found 5 rules..."
    private List<Map<String, Object>> rules;  // rule objects
    @JsonProperty("context_id")
    private String contextId;       // needed for chat
    private String pending_id;       // optional
}