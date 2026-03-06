package com.fisec_sse.dto.node;

import lombok.Data;

@Data
public class NodeUpdateDto {
    private String name;
    private Double amount;
    private String type;
}
