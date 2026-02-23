package com.fisec_sse.service;

import com.fisec_sse.dto.PredictionResponseDto;
import com.fisec_sse.dto.overviewResponseDto;
import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.entity.PredictionResponse;
import com.fisec_sse.entity.TransactionStatus;
import com.fisec_sse.repository.GoldLayer1Repo;
import com.fisec_sse.repository.PredictionRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class FinancialForecastService {

    @Autowired
    private GoldLayer1Repo goldLayer1Repo;

    @Autowired
    private PredictionRepository predictionRepository;

    private static final double OPENING_BALANCE = 100000000.0;

    /*
     * 🔥 MAIN ENTRY – USED BY SSE
     */
    public Map<String, Object> summarizeAllFromDb() {
        return summarizeOnlyValidated();
    }

    /*
     * 🔥 ONLY VALIDATED DATA
     */
    public Map<String, Object> summarizeOnlyValidated() {

        List<GoldLayer1> validated =
                goldLayer1Repo.findByStatus(TransactionStatus.VALIDATED);

        return summarize(validated);
    }


    public List<overviewResponseDto> overviewResponse() {

        List<GoldLayer1> validated =
                goldLayer1Repo.findByStatus(TransactionStatus.VALIDATED);

        Map<String, Object> summaryMap = summarize(validated);

        overviewResponseDto dto =
                (overviewResponseDto) summaryMap.get("data");

        return List.of(dto);
    }

    /*
     * 🔥 CORE SUMMARIZATION LOGIC
     */
    public Map<String, Object> summarize(List<GoldLayer1> data) {

        overviewResponseDto response = new overviewResponseDto();
        response.setTimestamp(
                ZonedDateTime.now(ZoneOffset.UTC)
                        .truncatedTo(ChronoUnit.SECONDS)
                        .toString()
        );

        Map<String, List<GoldLayer1>> grouped =
                data.stream()
                        .collect(Collectors.groupingBy(txn ->
                                txn.getCashFlow().toLowerCase()));

        List<GoldLayer1> inflows =
                grouped.getOrDefault("inflow", List.of());

        List<GoldLayer1> outflows =
                grouped.getOrDefault("outflow", List.of());

        double totalInflow = calculateTotal(inflows);
        double totalOutflow = calculateTotal(outflows);

        response.setTotalInflows(totalInflow);
        response.setTotalOutflows(totalOutflow);
        response.setNetCashFlow(
                OPENING_BALANCE + totalInflow - totalOutflow
        );
        response.setTotalCashPosition(totalInflow);

        response.setCashInflows(buildInflowDto(inflows));
        response.setCashOutflows(buildOutflowDto(inflows, outflows));
        response.setMarketHours(buildMarketHours());
        response.setCurrencies(buildCurrencySummary(inflows));

        attachLatestPrediction(response);

        Map<String, Object> wrapper = new HashMap<>();
        wrapper.put("data", response);
        return wrapper;
    }

    // ================================
    // Utility Methods
    // ================================

    private double calculateTotal(List<GoldLayer1> txns) {
        return txns.stream()
                .filter(txn -> txn.getAmount() != null)
                .mapToDouble(txn -> txn.getAmount().doubleValue())
                .sum();
    }

    private overviewResponseDto.CashInflows buildInflowDto(
            List<GoldLayer1> inflows) {

        Map<String, Double> hourly =
                inflows.stream()
                        .collect(Collectors.groupingBy(
                                txn -> txn.getCredtm()
                                        .toLocalTime()
                                        .truncatedTo(ChronoUnit.MINUTES)
                                        .toString(),
                                Collectors.summingDouble(txn ->
                                        txn.getAmount().doubleValue())
                        ));

        overviewResponseDto.CashInflows dto =
                new overviewResponseDto.CashInflows();

        dto.setTotalAmount(calculateTotal(inflows));
        dto.setHourlyInflows(new TreeMap<>(hourly));
        dto.setInflowGroups(new ArrayList<>());

        return dto;
    }

    private overviewResponseDto.CashOutflows buildOutflowDto(
            List<GoldLayer1> inflows,
            List<GoldLayer1> outflows) {

        Map<String, Double> hourly =
                outflows.stream()
                        .collect(Collectors.groupingBy(
                                txn -> txn.getCredtm()
                                        .toLocalTime()
                                        .truncatedTo(ChronoUnit.MINUTES)
                                        .toString(),
                                Collectors.summingDouble(txn ->
                                        txn.getAmount().doubleValue())
                        ));

        overviewResponseDto.CashOutflows dto =
                new overviewResponseDto.CashOutflows();

        dto.setTotalAmount(calculateTotal(outflows));
        dto.setHourlyOutflows(new TreeMap<>(hourly));
        dto.setOutflowGroups(new ArrayList<>());

        return dto;
    }

    private overviewResponseDto.MarketHours buildMarketHours() {

        LocalTime open = LocalTime.of(9, 30);
        LocalTime close = LocalTime.of(16, 0);

        ZonedDateTime nowET =
                ZonedDateTime.now(ZoneId.of("America/New_York"));

        LocalTime now = nowET.toLocalTime();

        overviewResponseDto.MarketHours hours =
                new overviewResponseDto.MarketHours();

        boolean isOpen =
                !now.isBefore(open) && !now.isAfter(close);

        hours.setOpen(isOpen);
        hours.setOpenTime(open.toString() + "Z");
        hours.setCloseTime(close.toString() + "Z");

        if (isOpen) {
            Duration elapsed = Duration.between(open, now);
            Duration remaining = Duration.between(now, close);
            hours.setTimeElapsed(formatDuration(elapsed));
            hours.setTimeRemaining(formatDuration(remaining));
        } else {
            hours.setTimeElapsed("00:00:00");
            hours.setTimeRemaining("00:00:00");
        }

        return hours;
    }

    private String formatDuration(Duration duration) {
        long seconds = duration.getSeconds();
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        long secs = seconds % 60;
        return String.format("%02d:%02d:%02d",
                hours, minutes, secs);
    }

    private List<overviewResponseDto.Currency> buildCurrencySummary(
            List<GoldLayer1> inflows) {

        Map<String, Double> currencyMap =
                inflows.stream()
                        .collect(Collectors.groupingBy(
                                GoldLayer1::getCurrency,
                                Collectors.summingDouble(txn ->
                                        txn.getAmount().doubleValue())
                        ));

        double total =
                currencyMap.values()
                        .stream()
                        .mapToDouble(Double::doubleValue)
                        .sum();

        return currencyMap.entrySet()
                .stream()
                .map(entry -> new overviewResponseDto.Currency(
                        entry.getKey(),
                        entry.getValue(),
                        total == 0 ? 0 :
                                (entry.getValue() / total) * 100
                ))
                .collect(Collectors.toList());
    }

    private void attachLatestPrediction(
            overviewResponseDto response) {

        Optional<PredictionResponse> latest =
                predictionRepository
                        .findTopByOrderByIdDesc();

        latest.ifPresent(p -> {

            PredictionResponseDto dto =
                    new PredictionResponseDto();

            dto.setId(p.getId());
            dto.setPredictionHour(p.getPredictionHour());
            dto.setNetCashflow(p.getNetCashflow());
            dto.setLiquidityLevel(p.getLiquidityLevel());
            dto.setCurrency(p.getCurrency());
            dto.setThresholdLimit(p.getThresholdLimit());
            dto.setConfidence(p.getConfidence());
            dto.setCreatedAt(p.getCreatedAt());
            dto.setTrend(p.getTrend());
            dto.setThresholdlimitdirection(
                    p.getThresholdLimitDirection()
            );

            response.setPredictionResponse(List.of(dto));
        });
    }
}
