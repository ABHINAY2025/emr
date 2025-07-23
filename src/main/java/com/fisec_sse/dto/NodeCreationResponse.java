package com.fisec_sse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
public class NodeCreationResponse {
    private boolean success;
    private String message;
    private NodeDetails data;

    @Data
    @AllArgsConstructor
    public static class NodeDetails {
        private String nodeKey;
        private String name;
        private Double amount;
        private String type;
        private String parentKey;
        private int level;
        private Instant createdAt;
    }
}
