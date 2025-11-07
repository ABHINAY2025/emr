package com.fisec_sse.dto;

import java.time.LocalDateTime;

/**
 * DTOs for Treasury Modules (record-based, no Lombok required):
 * 1) Cash Pooling
 * 2) Cash Sweep
 * 3) Reserve Management
 */
public final class TreasuryDTOs {

    public static record CashPoolingDTO(
            String masterAccount,
            String currency,
            Double balance,
            Double totalInflow,
            Double totalOutflow,
            Double netCashFlow,
            String status,
            LocalDateTime lastUpdated
    ) {}

    public static record CashSweepDTO(
            String masterAccount,
            String currency,
            String sweepDirection,
            Double totalInflow,
            Double totalOutflow,
            Double netFlow,
            String status,
            LocalDateTime lastSweepDate
    ) {}

    public static record ReserveDTO(
            String masterAccount,
            String currency,
            Double reservedAmount,
            Double totalInflow,
            Double totalOutflow,
            Double netCashFlow,
            String status,
            LocalDateTime lastUpdated
    ) {}
    public static record TransactionViewDTO(
            String msgId,
            String debtorName,
            String creditorName,
            String clearingNetwork,
            String cashFlow,
            String status,
            LocalDateTime settlementDate
    ) {}

}
