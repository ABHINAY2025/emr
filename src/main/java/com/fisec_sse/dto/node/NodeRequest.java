package com.fisec_sse.dto.node;

import lombok.Data;

@Data
public class NodeRequest {
    private String nodeKey;   // required
    private String name;
    private Double amount;
    private String parentKey; // now replaces parentId
    private String type;
}


