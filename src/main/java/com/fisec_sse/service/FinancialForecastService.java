package com.fisec_sse.service;

import com.fisec_sse.dto.ApiResponseDto;
import com.fisec_sse.dto.overviewResponseDto;
import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.repository.GoldLayer1Repo;
import com.fisec_sse.repository.PredictionRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class FinancialForecastService {

    @Autowired
    private  GoldLayer1Repo goldLayer1Repo;

    @Autowired
    private  PredictionRepository predictionRepository;

    private static final double THRESHOLD_LIMIT = 100000000.0;
    private static final double OPENING_BALANCE = 100000000.0;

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


            // ✅ Filter only today's date ✅ ! IMPORTANT 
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
            group.setValue(groupTotal);
            group.setChildren(children);

            outflowGroups.add(group);
        }

        // PredictionResponse
        double netCashFlow = OPENING_BALANCE + inflowTotal - outflowTotal;

        double thresholdPercent = outflowTotal != 0
                ? (THRESHOLD_LIMIT / outflowTotal) * 100
                : 100;

        double liquidityPercent = outflowTotal != 0
                ? (netCashFlow / outflowTotal) * 100
                : 100;

        // Populate PredictionResponse
    com.fisec_sse.entity.PredictionResponse entity = predictionRepository.findTopByOrderByCreatedAtDesc();

    if (entity != null) {
        ApiResponseDto.PredictionResponse prediction = new ApiResponseDto.PredictionResponse();
        prediction.setId(entity.getId());
        prediction.setPredictionHour(entity.getPredictionHour());
        prediction.setNetCashflow(entity.getNetCashflow());
        prediction.setLiquidityLevel(entity.getLiquidityLevel());
        prediction.setCurrency(entity.getCurrency());
        prediction.setTrend(entity.getTrend());
        prediction.setThresholdLimitDirection(entity.getThresholdLimitDirection());
        prediction.setConfidence(entity.getConfidence());
        prediction.setThresholdLimit(entity.getThresholdLimit());
        prediction.setCreatedAt(entity.getCreatedAt().toString());

        response.setPredictionResponse(List.of(prediction));
    } else {
        response.setPredictionResponse(List.of());
    }
        // Assemble final response
        ApiResponseDto.CashOutflows cashOutflows = new ApiResponseDto.CashOutflows();
        cashOutflows.setOutflowGroups(outflowGroups);
        response.setHourlyCashflow(hourly);
        response.setCashOutflows(cashOutflows);
        response.setTotalInflow(inflowTotal);
        response.setTotalOutflow(outflowTotal);
        response.setNetPosition(OPENING_BALANCE + inflowTotal - outflowTotal);


        return response;
    }

    private String extractHourKey(LocalDateTime timestamp) {
        if (timestamp == null) return "unknown";
        int hour = timestamp.getHour();
        return String.format("%02d:00", hour);
    }

    public List<overviewResponseDto> overviewResponse() {
        List<GoldLayer1> allData = goldLayer1Repo.findAll();
        return Collections.singletonList(overviewsumrize(allData));
    }

        public overviewResponseDto overviewsumrize(List<GoldLayer1> allData) {
            overviewResponseDto response = new overviewResponseDto();
            overviewResponseDto.HourlyCashFlow hourly = new overviewResponseDto.HourlyCashFlow();

            double inflowTotal = 0.0;
            double outflowTotal = 0.0;


            // Map structure: outflowType -> (paymentSystem -> amount)
            Map<String, Map<String, Double>> outflowMap = new HashMap<>();

            for (GoldLayer1 txn : allData) {
                String flow = txn.getCashFlow();
                double amount = txn.getAmount().doubleValue();


                // ✅ Filter only today's date ✅ ! IMPORTANT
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
            List<overviewResponseDto.OutflowGroup> outflowGroups = new ArrayList<>();
            for (Map.Entry<String, Map<String, Double>> entry : outflowMap.entrySet()) {
                String outflowType = entry.getKey();
                Map<String, Double> paymentSystemMap = entry.getValue();

                List<overviewResponseDto.OutflowChild> children = new ArrayList<>();
                double groupTotal = 0.0;

                for (Map.Entry<String, Double> paymentEntry : paymentSystemMap.entrySet()) {
                    String paymentSystem = paymentEntry.getKey();
                    double value = paymentEntry.getValue();
                    children.add(new overviewResponseDto.OutflowChild(paymentSystem, value));
                    groupTotal += value;
                }

                overviewResponseDto.OutflowGroup group = new overviewResponseDto.OutflowGroup();
                group.setName(outflowType);
                group.setValue(groupTotal);
                group.setChildren(children);

                outflowGroups.add(group);
            }

            // PredictionResponse
            double netCashFlow = OPENING_BALANCE + inflowTotal - outflowTotal;

            double thresholdPercent = outflowTotal != 0
                    ? (THRESHOLD_LIMIT / outflowTotal) * 100
                    : 100;

            double liquidityPercent = outflowTotal != 0
                    ? (netCashFlow / outflowTotal) * 100
                    : 100;

            // Populate PredictionResponse
            com.fisec_sse.entity.PredictionResponse entity = predictionRepository.findTopByOrderByCreatedAtDesc();

            if (entity != null) {
                overviewResponseDto.PredictionResponse prediction = new overviewResponseDto.PredictionResponse();
                prediction.setId(entity.getId());
                prediction.setPredictionHour(entity.getPredictionHour());
                prediction.setNetCashflow(entity.getNetCashflow());
                prediction.setLiquidityLevel(entity.getLiquidityLevel());
                prediction.setCurrency(entity.getCurrency());
                prediction.setTrend(entity.getTrend());
                prediction.setThresholdLimitDirection(entity.getThresholdLimitDirection());
                prediction.setConfidence(entity.getConfidence());
                prediction.setThresholdLimit(entity.getThresholdLimit());
                prediction.setCreatedAt(entity.getCreatedAt().toString());

                response.setPredictionResponse(List.of(prediction));
            } else {
                response.setPredictionResponse(List.of());
            }
            // Assemble final response
            overviewResponseDto.CashOutflows cashOutflows = new overviewResponseDto.CashOutflows();
            cashOutflows.setOutflowGroups(outflowGroups);
            response.setHourlyCashflow(hourly);
            response.setCashOutflows(cashOutflows);
            response.setTotalInflow(inflowTotal);
            response.setTotalOutflow(outflowTotal);
            response.setNetPosition(OPENING_BALANCE + inflowTotal - outflowTotal);


            return response;
        }
}