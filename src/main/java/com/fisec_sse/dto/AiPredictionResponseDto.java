package com.fisec_sse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AiPredictionResponseDto {
    private String id;
    private String name;
    private String type;
    private int minInvestment;
    private double expectedReturn;
    private String expectedTrend;
    private String liquidity;
    private String investedDate;
    private String trendAnalysis;
    private double confidence;
    private String riskRating;
    private String marketTrend;
    private String aiRecommendation;
    private List<String> predictedFactors;
}
