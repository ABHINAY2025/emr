package com.fisec_sse.service;

import com.fisec_sse.dto.ApiResponseDto;
import com.fisec_sse.dto.overviewResponseDto;
import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.repository.GoldLayer1Repo;
import com.fisec_sse.repository.PredictionRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class FinancialForecastService {

    @Autowired
    private  GoldLayer1Repo goldLayer1Repo;

    @Autowired
    private  PredictionRepository predictionRepository;

    private static final double THRESHOLD_LIMIT = 100000000.0;
    private static final double OPENING_BALANCE = 100000000.0;

    public Map<String, Object> summarizeAllFromDb() {
        return summarize();
    }

    public Map<String, Object> summarize() {
    List<GoldLayer1> allData = goldLayer1Repo.findAll();  // Ideally filter by today's date in query

    overviewResponseDto response = new overviewResponseDto();
    response.setTimestamp(OffsetDateTime.now().toString());

    // Step 1: Split inflows/outflows
    Map<String, List<GoldLayer1>> grouped = groupByCashFlow(allData);
    List<GoldLayer1> inflows = grouped.getOrDefault("inflow", List.of());
    List<GoldLayer1> outflows = grouped.getOrDefault("outflow", List.of());

    double totalInflow = calculateTotal(inflows);
    double totalOutflow = calculateTotal(outflows);

    response.setTotalInflows(totalInflow);
    response.setTotalOutflows(totalOutflow);
    response.setNetCashFlow(OPENING_BALANCE + totalInflow - totalOutflow);
    response.setTotalCashPosition(totalInflow);  // Replace with logic if needed

    // Step 2: Inflow details
    overviewResponseDto.CashInflows inflowDto = buildInflowDto(inflows);
    response.setCashInflows(inflowDto);

    // Step 3: Outflow details
    overviewResponseDto.CashOutflows outflowDto = buildOutflowDto(outflows, allData);
    response.setCashOutflows(outflowDto);

    // Step 4: Market hours (can be static or dynamic)
    response.setMarketHours(buildMarketHours());

    // Step 5: Currency summary
    response.setCurrencies(buildCurrencySummary(inflows));

    // Step 6: Prediction placeholder
    response.setPredictionResponse(List.of());

        Map<String, Object> responseWrapper = new HashMap<>();
    responseWrapper.put("data", response);

    return responseWrapper;
}

// ---------- Utility Functions ----------

private Map<String, List<GoldLayer1>> groupByCashFlow(List<GoldLayer1> data) {
    return data.stream()
            .collect(Collectors.groupingBy(txn -> txn.getCashFlow().toLowerCase()));
}

private double calculateTotal(List<GoldLayer1> txns) {
    return txns.stream().mapToDouble(txn -> txn.getAmount().doubleValue()).sum();
}
    List<overviewResponseDto.InflowGroup> inflowGroups = new ArrayList<>();

private overviewResponseDto.CashInflows buildInflowDto(List<GoldLayer1> inflows) {
    Map<String, Double> inflowByHour = inflows.stream()
            .collect(Collectors.groupingBy(
                    txn -> txn.getCredtm().toLocalTime().truncatedTo(ChronoUnit.HOURS).toString().substring(0, 5),
                    Collectors.summingDouble(txn -> txn.getAmount().doubleValue())
            ));

    Map<String, Map<String, Double>> inflowMap = new HashMap<>();
    double totalInflow = 0.0;

    for (GoldLayer1 txn : inflows) {
        double amount = txn.getAmount().doubleValue();
        totalInflow += amount;

        String inflowType = txn.getOutflowType();
        String paymentSystem = txn.getPaymentSystem();
        if (inflowType == null || paymentSystem == null) continue;

        inflowMap
                .computeIfAbsent(inflowType.toLowerCase(), k -> new HashMap<>())
                .merge(paymentSystem.toUpperCase(), amount, Double::sum);
    }

    for (Map.Entry<String, Map<String, Double>> entry : inflowMap.entrySet()) {
        String inflowType = entry.getKey();
        Map<String, Double> paymentMap = entry.getValue();

        List<overviewResponseDto.InflowChild> children = new ArrayList<>();
        double groupTotal = 0.0;
        int groupCount = 0;

        for (Map.Entry<String, Double> childEntry : paymentMap.entrySet()) {
            String paymentSystem = childEntry.getKey();
            double value = childEntry.getValue();
            int count = 1; // You have no count data, so default to 1

            children.add(new overviewResponseDto.InflowChild(paymentSystem, value, count));
            groupTotal += value;
            groupCount += count;
        }

        overviewResponseDto.InflowGroup group = new overviewResponseDto.InflowGroup();
        group.setCategory(inflowType);
        group.setAmount(groupTotal);
        group.setCount(groupCount);
        group.setChildren(children);
        inflowGroups.add(group);
    }



    overviewResponseDto.CashInflows inflowDto = new overviewResponseDto.CashInflows();
    inflowDto.setTotalAmount(totalInflow);
    inflowDto.setHourlyInflows(inflowByHour);
    inflowDto.setInflowGroups(inflowGroups);
    return inflowDto;
}

private overviewResponseDto.CashOutflows buildOutflowDto(List<GoldLayer1> outflows, List<GoldLayer1> allData) {
    Map<String, Double> outflowByHour = outflows.stream()
            .collect(Collectors.groupingBy(
                    txn -> txn.getCredtm().toLocalTime().truncatedTo(ChronoUnit.HOURS).toString().substring(0, 5),
                    Collectors.summingDouble(txn -> txn.getAmount().doubleValue())
            ));

    Map<String, Map<String, double[]>> outflowMap = new HashMap<>();

    overviewResponseDto.HourlyCashFlow hourly = new overviewResponseDto.HourlyCashFlow();
    for (GoldLayer1 txn : allData) {
        String flow = txn.getCashFlow();
        double amount = txn.getAmount().doubleValue();
        String hourKey = extractHourKey(txn.getCredtm());

        if ("inflow".equalsIgnoreCase(flow)) {
            hourly.getInflows().merge(hourKey, amount, Double::sum);
        } else if ("outflow".equalsIgnoreCase(flow)) {
            hourly.getOutflows().merge(hourKey, amount, Double::sum);
            String outflowType = txn.getOutflowType();
            String paymentSystem = txn.getPaymentSystem();
            if (outflowType == null || paymentSystem == null) continue;

            outflowMap
                .computeIfAbsent(outflowType.toLowerCase(), k -> new HashMap<>())
                .compute(paymentSystem.toUpperCase(), (k, v) -> {
                    if (v == null) return new double[]{amount, 1};
                    v[0] += amount;
                    v[1] += 1;
                    return v;
                });
        }
    }

    List<overviewResponseDto.OutflowGroup> outflowGroups = new ArrayList<>();
    for (var entry : outflowMap.entrySet()) {
        String outflowType = entry.getKey();
        Map<String, double[]> paymentMap = entry.getValue();

        List<overviewResponseDto.OutflowChild> children = new ArrayList<>();
        double groupTotal = 0.0;
        int groupCount = 0;

        for (var childEntry : paymentMap.entrySet()) {
            double[] val = childEntry.getValue();
            children.add(new overviewResponseDto.OutflowChild(childEntry.getKey(), val[0], (int) val[1]));
            groupTotal += val[0];
            groupCount += val[1];
        }

        overviewResponseDto.OutflowGroup group = new overviewResponseDto.OutflowGroup();
        group.setName(outflowType);
        group.setValue(groupTotal);
        group.setCount(groupCount);
        group.setChildren(children);
        outflowGroups.add(group);
    }

    overviewResponseDto.CashOutflows outflowDto = new overviewResponseDto.CashOutflows();
    outflowDto.setTotalAmount(calculateTotal(outflows));
    outflowDto.setHourlyOutflows(outflowByHour);
    outflowDto.setOutflowGroups(outflowGroups);
    return outflowDto;
}

private overviewResponseDto.MarketHours buildMarketHours() {
    overviewResponseDto.MarketHours hours = new overviewResponseDto.MarketHours();
    hours.setOpen(true);
    hours.setOpenTime("09:00:00Z");
    hours.setCloseTime("17:00:00Z");
    hours.setTimeElapsed("01:30:00");     // Replace with logic if needed
    hours.setTimeRemaining("06:30:00");
    return hours;
}

private List<overviewResponseDto.Currency> buildCurrencySummary(List<GoldLayer1> inflows) {
    Map<String, Double> currencyMap = inflows.stream()
            .collect(Collectors.groupingBy(
                    GoldLayer1::getCurrency,
                    Collectors.summingDouble(txn -> txn.getAmount().doubleValue())
            ));

    double total = currencyMap.values().stream().mapToDouble(Double::doubleValue).sum();

    return currencyMap.entrySet().stream()
            .map(entry -> {
                String currency = entry.getKey();
                double amount = entry.getValue();
                double percent = total == 0 ? 0.0 : (amount / total) * 100;
                return new overviewResponseDto.Currency(currency, amount, percent);
            }).collect(Collectors.toList());
}


    private String extractHourKey(LocalDateTime timestamp) {
        if (timestamp == null) return "unknown";
        int hour = timestamp.getHour();
        return String.format("%02d:00", hour);
    }

public List<overviewResponseDto> overviewResponse() {
    List<GoldLayer1> allData = goldLayer1Repo.findAll();  // Ideally filter by today's date in query

    overviewResponseDto response = new overviewResponseDto();
    response.setTimestamp(OffsetDateTime.now().toString());

    // Grouping inflows and outflows
    Map<String, List<GoldLayer1>> grouped = allData.stream()
            // .filter(txn -> txn.getCredtm() != null && txn.getCredtm().toLocalDate().isEqual(LocalDate.now()))
            .collect(Collectors.groupingBy(txn -> txn.getCashFlow().toLowerCase())); // "inflow" / "outflow"

    List<GoldLayer1> inflows = grouped.getOrDefault("inflow", List.of());
    List<GoldLayer1> outflows = grouped.getOrDefault("outflow", List.of());
//    System.out.println("inflow"+inflows);

    double totalInflow = inflows.stream().mapToDouble(txn -> txn.getAmount().doubleValue()).sum();
    double totalOutflow = outflows.stream().mapToDouble(txn -> txn.getAmount().doubleValue()).sum();
    double netCashFlow = totalInflow - totalOutflow;
//    System.out.println(netCashFlow);

    response.setTotalInflows(totalInflow);
    response.setTotalOutflows(totalOutflow);
    response.setNetCashFlow(OPENING_BALANCE + totalInflow - totalOutflow);
    response.setTotalCashPosition(totalInflow); // or use your logic for net position

    // Hourly inflows
Map<String, Double> inflowByHour = inflows.stream()
        .collect(Collectors.groupingBy(
                txn -> txn.getCredtm().toLocalTime().truncatedTo(ChronoUnit.HOURS).toString().substring(0, 5),
                Collectors.summingDouble(txn -> txn.getAmount().doubleValue())
        ));

// double totalInflow = 0.0;
Map<String, Map<String, Double>> inflowMap = new HashMap<>();

for (GoldLayer1 txn : allData) {
    String flow = txn.getCashFlow();
    double amount = txn.getAmount().doubleValue();

    if ("inflow".equalsIgnoreCase(flow)) {
        totalInflow += amount;

        String inflowType = txn.getOutflowType(); // Assuming you have a field like this
        String paymentSystem = txn.getPaymentSystem();

        if (inflowType == null || paymentSystem == null) continue;

        inflowMap
                .computeIfAbsent(inflowType.toLowerCase(), k -> new HashMap<>())
                .merge(paymentSystem.toUpperCase(), amount, Double::sum);
    }
}

        // Create structured inflow groups
    List<overviewResponseDto.InflowGroup> inflowGroups = new ArrayList<>();

    for (Map.Entry<String, Map<String, Double>> entry : inflowMap.entrySet()) {
        String inflowType = entry.getKey();
        Map<String, Double> paymentMap = entry.getValue(); // ✅ matches actual type

        List<overviewResponseDto.InflowChild> children = new ArrayList<>();
        double groupTotal = 0.0;
        int groupCount = 0;

        for (Map.Entry<String, Double> childEntry : paymentMap.entrySet()) {
            String paymentSystem = childEntry.getKey();
            double value = childEntry.getValue();
            int count = 1; // Default count

            children.add(new overviewResponseDto.InflowChild(paymentSystem, value, count));
            groupTotal += value;
            groupCount += count;
        }

        overviewResponseDto.InflowGroup group = new overviewResponseDto.InflowGroup();
        group.setCategory(inflowType);
        group.setAmount(groupTotal);
        group.setCount(groupCount);
        group.setChildren(children);
        inflowGroups.add(group);
    }

    // Set in response DTO
        overviewResponseDto.CashInflows inflowDto = new overviewResponseDto.CashInflows();
        inflowDto.setTotalAmount(totalInflow);
        inflowDto.setHourlyInflows(inflowByHour);
        inflowDto.setInflowGroups(inflowGroups);
        response.setCashInflows(inflowDto);


            // Hourly outflows
            Map<String, Double> outflowByHour = outflows.stream()
                    .collect(Collectors.groupingBy(
                            txn -> txn.getCredtm().toLocalTime().truncatedTo(ChronoUnit.HOURS).toString().substring(0, 5),
                            Collectors.summingDouble(txn -> txn.getAmount().doubleValue())
                    ));

                overviewResponseDto.HourlyCashFlow hourly = new overviewResponseDto.HourlyCashFlow();

                double inflowTotal = 0.0;
                double outflowTotal = 0.0;

                // Map structure: outflowType -> (paymentSystem -> amount)
                Map<String, Map<String, double[]>> outflowMap = new HashMap<>();

        for (GoldLayer1 txn : allData) {
            String flow = txn.getCashFlow();
            double amount = txn.getAmount().doubleValue();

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
                    .compute(paymentSystem.toUpperCase(), (k, v) -> {
                        if (v == null) return new double[]{amount, 1}; // new amount & count = 1
                        v[0] += amount; // sum amount
                        v[1] += 1;      // increment count
                        return v;
                    });
            }
        }



        // Create structured cash outflow response
            List<overviewResponseDto.OutflowGroup> outflowGroups = new ArrayList<>();

            for (Map.Entry<String, Map<String, double[]>> entry : outflowMap.entrySet()) {
                String outflowType = entry.getKey();
                Map<String, double[]> paymentSystemMap = entry.getValue();

                List<overviewResponseDto.OutflowChild> children = new ArrayList<>();
                double groupTotal = 0.0;
                int groupCount = 0;

                for (Map.Entry<String, double[]> paymentEntry : paymentSystemMap.entrySet()) {
                    String paymentSystem = paymentEntry.getKey();
                    double[] valueAndCount = paymentEntry.getValue();
                    double value = valueAndCount[0];
                    int count = (int) valueAndCount[1];

                    children.add(new overviewResponseDto.OutflowChild(paymentSystem, value, count));
                    groupTotal += value;
                    groupCount += count;  // ✅ sum the counts here
                }

                overviewResponseDto.OutflowGroup group = new overviewResponseDto.OutflowGroup();
                group.setName(outflowType);
                group.setValue(groupTotal);
                group.setCount(groupCount);  // ✅ set count correctly
                group.setChildren(children);
                outflowGroups.add(group);
            }

    overviewResponseDto.CashOutflows outflowDto = new overviewResponseDto.CashOutflows();
    outflowDto.setTotalAmount(totalOutflow);
    outflowDto.setHourlyOutflows(outflowByHour);
    outflowDto.setOutflowGroups(outflowGroups);
    response.setCashOutflows(outflowDto);

    // Market hours
    overviewResponseDto.MarketHours hours = new overviewResponseDto.MarketHours();
    hours.setOpen(true);
    hours.setOpenTime("09:00:00Z");
    hours.setCloseTime("17:00:00Z");
    hours.setTimeElapsed("01:30:00");     // Static or calculate based on current time
    hours.setTimeRemaining("06:30:00");
    response.setMarketHours(hours);

    // Currencies – Optional logic
// ✅ Calculate currency-wise amounts from inflows
Map<String, Double> currencyMap = inflows.stream()
        .collect(Collectors.groupingBy(
                txn -> txn.getCurrency(),
                Collectors.summingDouble(txn -> txn.getAmount().doubleValue())
        ));

        // ✅ Total inflow (already calculated)
        double totalInflowForCurrency = currencyMap.values().stream().mapToDouble(Double::doubleValue).sum();

        // ✅ Build currency list
        List<overviewResponseDto.Currency> currencyList = currencyMap.entrySet().stream()
                .map(entry -> {
                    String currency = entry.getKey();
                    double amount = entry.getValue();
                    double percentage = totalInflowForCurrency == 0 ? 0.0 : (amount / totalInflowForCurrency) * 100;
                    return new overviewResponseDto.Currency(currency, amount, percentage);
                })
                .collect(Collectors.toList());

        // ✅ Set in response
        response.setCurrencies(currencyList);


    response.setPredictionResponse(List.of());  // Keep empty for now
    return List.of(response);
}

}