package com.fisec_sse.dto.Rules;


import lombok.Data;

@Data
public class ConditionDTO {

    private String field;
    private String operator;
    private Object value;
    private String dataType;

}