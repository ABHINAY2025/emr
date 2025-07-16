package com.fisec_sse.entity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "prediction_response")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PredictionResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "prediction_hour")
    private String predictionHour;

    @Column(name = "net_cashflow")
    private Double netCashflow;

    @Column(name = "liquidity_level")
    private String liquidityLevel;

    @Column(name = "currency")
    private String currency;

    @Column(name = "trend")
    private String trend;

    @Column(name = "threshold_limit_direction")
    private String thresholdLimitDirection;

    @Column(name = "confidence")
    private Double confidence;

    @Column(name = "threshold_limit")
    private Double thresholdLimit;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
