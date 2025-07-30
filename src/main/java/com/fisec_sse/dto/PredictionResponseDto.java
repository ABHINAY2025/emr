package com.fisec_sse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PredictionResponseDto {
    private int id;
    private String predictionHour;
    private double netCashflow;
    private String liquidityLevel;
    private String currency;
    private Double confidence;
    private double thresholdLimit;
    private String createdAt;
    private String trend;
    private String thresholdlimitdirection;
}

//threshold_limitdirection