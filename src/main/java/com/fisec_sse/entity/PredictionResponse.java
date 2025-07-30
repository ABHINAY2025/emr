package com.fisec_sse.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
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
