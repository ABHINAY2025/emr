package com.fisec_sse.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "fraud_detections", schema = "public")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FraudDetection {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(name = "msgid")
    private String msgId;

    @Column(name = "anomaly_score")
    private BigDecimal anomalyScore;

    @Column(name = "detection_timestamp")
    private LocalDateTime detectionTimestamp;

    @Column(name = "fraud_type")
    private String fraudType;
}
