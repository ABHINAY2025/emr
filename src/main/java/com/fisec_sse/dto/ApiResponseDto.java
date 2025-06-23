package com.fisec_sse.dto;

import lombok.Data;

import java.util.List;

@Data
public class ApiResponseDto {

    private AiInsights aiInsights;
    private List<Liquidity> liquidityLevel;
    private HourlyCashFlow hourlyCashflow;
    private CashOutflows cashOutflows;

    @Data
    public static class AiInsights {
        private double netCashFlow;
    }

    @Data
    public static class Liquidity {
        private double liquidityLevel;
        private double thresholdLimitPercent;
//        private double thresholdLimit;
    }

    @Data
    public static class HourlyCashFlow {
        private final java.util.Map<String, Double> inflows = new java.util.HashMap<>();
        private final java.util.Map<String, Double> outflows = new java.util.HashMap<>();
    }

    @Data
    public static class CashOutflows {
        private List<OutflowGroup> outflowGroups;
    }

    @Data
    public static class OutflowGroup {
        private String name; // outflowType like "Salaries"
        private double total;
        private List<OutflowChild> children;
    }

    @Data
    public static class OutflowChild {
        private String name; // paymentSystem like "FED"
        private double value;

        public OutflowChild(String name, double value) {
            this.name = name;
            this.value = value;
        }
    }
}
