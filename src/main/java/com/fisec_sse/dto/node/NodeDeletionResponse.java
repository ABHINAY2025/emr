// src/main/java/com/fisec_sse/dto/NodeDeletionResponse.java
package com.fisec_sse.dto.node;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class NodeDeletionResponse {
    private boolean success;
    private String message;
    private String deletedNodeKey;
    private List<String> affectedChildren;
}
