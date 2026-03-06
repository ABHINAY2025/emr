package com.fisec_sse.dto.node;

import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
public class DTOwrapperNodes {
    private List<NodeDto> nodes;
    private Metadata metadata;

    @Data
    public static class Metadata {
        private Instant lastUpdated;
        private int totalNodes;
        private int maxDepth;
    }
}
