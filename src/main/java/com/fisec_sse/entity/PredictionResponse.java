package com.fisec_sse.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "prediction_responses")
public class PredictionResponse {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private int id;
    private String predictionHour;
    private double netCashflow;
    private String liquidityLevel;
    private String currency;
    private String trend;
    private String thresholdLimitDirection;
    private Double confidence;
    private double thresholdLimit;
    private String createdAt;
}
