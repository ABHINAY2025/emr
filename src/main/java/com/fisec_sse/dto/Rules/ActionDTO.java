package com.fisec_sse.dto.Rules;

import lombok.Data;

@Data
public class ActionDTO {

    // For Customer & Bank rule
    private String action;

    // For Network rule
    private String field;
    private String value;

}