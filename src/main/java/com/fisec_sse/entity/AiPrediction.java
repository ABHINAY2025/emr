package com.fisec_sse.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Entity
@Data
@Table(name = "ai_predictions1")
public class AiPrediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fund_name")
    private String fundName;

    @Column(name = "ai_recommendation")
    private String aiRecommendation;

    @Column(name = "trend_analysis")
    private String trendAnalysis;

    @Column(name = "min_investment_amount")
    private String minInvestmentAmount;

    @Column(name = "ml_confidence_score")
    private String mlConfidenceScore;

    @Column(name = "expected_returns")
    private double expectedReturns;

    @Column(name = "expected_trend")
    private String expectedTrend;

    @Column(name = "market_trend")
    private String marketTrend;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "prediction_factors", columnDefinition = "json")
    private List<String> predictionFactors;


    @Column(name = "created_at", updatable = false, insertable = false)
    private LocalDateTime createdAt;
}
