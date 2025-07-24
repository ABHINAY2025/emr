package com.fisec_sse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CounterpartyPositionDTO {
    private String name;
    private String status;
    private double inflowAmount;
    private double outflowAmount;
    private double netPosition;
    private String currency;
    private String riskRating;
    private ZonedDateTime lastTransaction;
    private double exposureLimit;
    private double currentExposure;
    private double utilizationPercent;
    private List<TransactionDTO> transactions;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TransactionDTO {
        private String id;
        private String type;
        private double amount;
        private ZonedDateTime timestamp;
        private String description;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CounterpartyPositionsResponseDTO {
        private Map<String, CounterpartyPositionDTO> counterpartyPositions;
    }
}
