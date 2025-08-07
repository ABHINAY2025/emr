package com.fisec_sse.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class overviewResponseDto {

    private String timestamp;
//    private double totalCashPosition;
//    private double totalInflows;
//    private double totalOutflows;
//    private double netCashFlow;

    @JsonSerialize(using = HumanReadableDoubleSerializer.class)
    private double totalCashPosition;

    @JsonSerialize(using = HumanReadableDoubleSerializer.class)
    private double totalInflows;

    @JsonSerialize(using = HumanReadableDoubleSerializer.class)
    private double totalOutflows;

    @JsonSerialize(using = HumanReadableDoubleSerializer.class)
    private double netCashFlow;

    private List<PredictionResponseDto> predictionResponse;

    private CashInflows cashInflows;
    private CashOutflows cashOutflows;
    private MarketHours marketHours;
    private List<Currency> currencies;

    public static class HumanReadableDoubleSerializer extends JsonSerializer<Double> {

        @Override
        public void serialize(Double value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
            if (value >= 1_000_000_000) {
                gen.writeString(String.format("%.1fB", value / 1_000_000_000));
            } else if (value >= 1_000_000) {
                gen.writeString(String.format("%.1fM", value / 1_000_000));
            } else if (value >= 1_000) {
                gen.writeString(String.format("%.1fK", value / 1_000));
            } else {
                gen.writeString(String.format("%.0f", value));
            }
        }
    }


    // -------------------- Hourly Flow --------------------
    @Data
    public static class HourlyCashFlow {
        private final Map<String, Double> inflows = new java.util.HashMap<>();
        private final Map<String, Double> outflows = new java.util.HashMap<>();
    }

    // -------------------- Cash Inflows --------------------
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CashInflows {
        private double totalAmount;
        private List<InflowGroup> inflowGroups;
        private Map<String, Double> hourlyInflows;


    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class InflowGroup {
        private String category;
        private double amount;
        private int count;
        private List<InflowChild> children;
    }

    @Data
    @NoArgsConstructor
    public static class InflowChild {
        private String name;
        private double amount;
        private int count;

        public InflowChild(String name, double amount, int count) {
            this.name = name;
            this.amount = amount;
            this.count = count;
        }
    }

    // -------------------- Cash Outflows --------------------
@Data
public static class CashOutflows {
    private double totalAmount;
    private List<OutflowGroup> outflowGroups;
    private Map<String, Double> hourlyOutflows;
}

@Data
@AllArgsConstructor
@NoArgsConstructor
public static class OutflowGroup {
    private String name;                        // e.g., "Payables"
    private double value;                       // total amount
    private int count;                          // total number of transactions
    private List<OutflowChild> children;        // subcategories like "Trade Payables"
}

@Data
@NoArgsConstructor
    public static class OutflowChild {
        private String name; // paymentSystem like "FED"
        private double value;
        private int count;

        public OutflowChild(String name, double value, int count) {
            this.name = name;
            this.value = value;
            this.count = count;
        }
    }


    // -------------------- Market Hours --------------------
    @Data
    public static class MarketHours {
        private boolean Open;
        private String openTime;
        private String closeTime;
        private String timeElapsed;
        private String timeRemaining;
    }

    // -------------------- Currencies --------------------
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Currency {
        private String code;
        private double balance;
        private double percentage;

    }


}
