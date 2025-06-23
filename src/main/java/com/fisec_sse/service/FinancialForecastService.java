package com.fisec_sse.service;

import com.fisec_sse.dto.ApiResponseDto;
import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.entity.Gold_Layer;
import com.fisec_sse.repository.GoldLayer1Repo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class FinancialForecastService {

    @Autowired
    private final GoldLayer1Repo goldLayer1Repo;

    private static final double THRESHOLD_LIMIT = 100000000.0;
    private static final double OPENING_BALANCE = 100000000.0;

    public FinancialForecastService(GoldLayer1Repo goldLayer1Repo) {
        this.goldLayer1Repo = goldLayer1Repo;
    }

    public ApiResponseDto summarizeAllFromDb() {
        List<GoldLayer1> allData = goldLayer1Repo.findAll();
        return summarize(allData);
    }

    public ApiResponseDto summarize(List<GoldLayer1> transactions) {
        ApiResponseDto response = new ApiResponseDto();
        ApiResponseDto.HourlyCashFlow hourly = new ApiResponseDto.HourlyCashFlow();

        double inflowTotal = 0.0;
        double outflowTotal = 0.0;

        // Map structure: outflowType -> (paymentSystem -> amount)
        Map<String, Map<String, Double>> outflowMap = new HashMap<>();

        for (GoldLayer1 txn : transactions) {
            String flow = txn.getCashFlow();
            double amount = txn.getAmount().doubleValue();

            // ✅ Filter only today's date
            if (txn.getCredtm() == null || !txn.getCredtm().toLocalDate().isEqual(java.time.LocalDate.now())) {
                continue;
            }

            String hourKey = extractHourKey(txn.getCredtm());

            if ("inflow".equalsIgnoreCase(flow)) {
                inflowTotal += amount;
                hourly.getInflows().merge(hourKey, amount, Double::sum);
            } else if ("outflow".equalsIgnoreCase(flow)) {
                outflowTotal += amount;
                hourly.getOutflows().merge(hourKey, amount, Double::sum);

                String outflowType = txn.getOutflowType();
                String paymentSystem = txn.getPaymentSystem();

                if (outflowType == null || paymentSystem == null) continue;

                outflowMap
                        .computeIfAbsent(outflowType.toLowerCase(), k -> new HashMap<>())
                        .merge(paymentSystem.toUpperCase(), amount, Double::sum);
            }
        }


        // Create structured cash outflow response
        List<ApiResponseDto.OutflowGroup> outflowGroups = new ArrayList<>();
        for (Map.Entry<String, Map<String, Double>> entry : outflowMap.entrySet()) {
            String outflowType = entry.getKey();
            Map<String, Double> paymentSystemMap = entry.getValue();

            List<ApiResponseDto.OutflowChild> children = new ArrayList<>();
            double groupTotal = 0.0;

            for (Map.Entry<String, Double> paymentEntry : paymentSystemMap.entrySet()) {
                String paymentSystem = paymentEntry.getKey();
                double value = paymentEntry.getValue();
                children.add(new ApiResponseDto.OutflowChild(paymentSystem, value));
                groupTotal += value;
            }

            ApiResponseDto.OutflowGroup group = new ApiResponseDto.OutflowGroup();
            group.setName(outflowType);
            group.setTotal(groupTotal);
            group.setChildren(children);

            outflowGroups.add(group);
        }

        // AI Insight
        ApiResponseDto.AiInsights insights = new ApiResponseDto.AiInsights();
        insights.setNetCashFlow(OPENING_BALANCE + inflowTotal - outflowTotal);

        // Liquidity
        double thresholdPercent = outflowTotal != 0
                ? (THRESHOLD_LIMIT / outflowTotal) * 100
                : 100;

        double liquidityPercent = outflowTotal != 0
                ? ((OPENING_BALANCE + inflowTotal - outflowTotal) / outflowTotal) * 100
                : 100;

        ApiResponseDto.Liquidity liquidity = new ApiResponseDto.Liquidity();

        liquidity.setThresholdLimitPercent(Math.round(thresholdPercent * 100.0) / 100.0);
        liquidity.setLiquidityLevel(Math.round(liquidityPercent * 100.0) / 100.0);




        // Assemble final response
        ApiResponseDto.CashOutflows cashOutflows = new ApiResponseDto.CashOutflows();
        cashOutflows.setOutflowGroups(outflowGroups);

        response.setAiInsights(insights);
        response.setLiquidityLevel(List.of(liquidity));
        response.setHourlyCashflow(hourly);
        response.setCashOutflows(cashOutflows);

        return response;
    }

    private String extractHourKey(LocalDateTime timestamp) {
        if (timestamp == null) return "unknown";
        int hour = timestamp.getHour();
        return String.format("%02d:00", hour);
    }
}
