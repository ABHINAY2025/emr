package com.fisec_sse.dto.fraud;

import lombok.Data;

@Data
public class FraudDetectionResponse {

    private String status;   // Can be null
    private String reason;
    private Double fraudScore;
}