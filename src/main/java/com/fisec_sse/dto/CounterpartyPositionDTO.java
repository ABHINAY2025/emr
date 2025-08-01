package com.fisec_sse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
public class CounterpartyPositionDTO {
    private String counterpartyName;
    private String status;
    private double inflowAmount;
    private double outflowAmount;
    private double netPosition;
    private ZonedDateTime lastTransactionTime;

    public CounterpartyPositionDTO(String counterpartyName, String status, double inflowAmount, double outflowAmount, double netPosition, ZonedDateTime lastTransactionTime) {
        this.counterpartyName = counterpartyName;
        this.status = status;
        this.inflowAmount = inflowAmount;
        this.outflowAmount = outflowAmount;
        this.netPosition = netPosition;
        this.lastTransactionTime = lastTransactionTime;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CounterpartyPositionsResponseDTO {
        private Map<String, CounterpartyPositionDTO> counterpartyPositions;
    }
}
