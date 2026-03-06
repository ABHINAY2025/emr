package com.fisec_sse.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "dashboard_metrics")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardMetrics {

    @Id
    private Integer id;

    @Version
    private Long version;   // 🔥 prevents race condition overwrite

    private Long totalTransactions;
    private BigDecimal totalAmount;

    private Long stpTransactions;
    private BigDecimal stpAmount;

    private Long repairedTransactions;
    private BigDecimal repairedAmount;

    private Long repairPendingTransactions;
    private BigDecimal repairPendingAmount;

    private Long fraudTransactions;
    private BigDecimal fraudAmount;

    private Long suspiciousTransactions;
    private BigDecimal suspiciousAmount;

    private Long autoCorrectedTransactions;
    private BigDecimal autoCorrectedAmount;

    private Long onHoldTransactions;
    private BigDecimal onHoldAmount;

    @Column(name = "tier1transactions")
    private Long tier1Transactions;

    @Column(name = "tier2transactions")
    private Long tier2Transactions;

    @Column(name = "tier3transactions")
    private Long tier3Transactions;
}