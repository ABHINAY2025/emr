package com.fisec_sse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponseDto {

    private List<PredictionResponse> predictionResponse;
    private HourlyCashFlow hourlyCashflow;
    private CashOutflows cashOutflows;


    private double totalInflow;
    private double totalOutflow;
    private double netPosition;

     @Data
    public static class PredictionResponse {
        private int id;
        private String predictionHour; // ISO timestamp string
        private double netCashflow;
        private String liquidityLevel;
        private String currency;
        private String trend;
        private String thresholdLimitDirection;
        private Double confidence;
        private double thresholdLimit;
        private String createdAt; // or LocalDateTime if you're parsing the timestamp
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
        private double value;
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
