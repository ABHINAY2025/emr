package com.fisec_sse.service;

import com.fisec_sse.dto.ApiResponseDto;
import com.fisec_sse.dto.overviewResponseDto;
import com.fisec_sse.entity.GoldLayer1;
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
    private  GoldLayer1Repo goldLayer1Repo;

    @Autowired
    private  PredictionRepository predictionRepository;

    private static final double THRESHOLD_LIMIT = 100000000.0;
    private static final double OPENING_BALANCE = 100000000.0;

    public Map<String, Object> summarizeAllFromDb() {
        return summarize();
    }

    public Map<String, Object> summarize() {
        List<GoldLayer1> allData = goldLayer1Repo.findAll();  // Ideally filter by today's date in DB

        // Optional filter flag
        boolean filterByToday = true;

        // Filter data by today's date if flag is true
        Stream<GoldLayer1> filteredStream = allData.stream();
        if (filterByToday) {
            filteredStream = filteredStream.filter(txn ->
                    txn.getCredtm() != null && txn.getCredtm().toLocalDate().isEqual(LocalDate.now()));
        }
        List<GoldLayer1> filteredData = filteredStream.collect(Collectors.toList());

        overviewResponseDto response = new overviewResponseDto();
        response.setTimestamp(OffsetDateTime.now().toString());

        // Step 1: Split inflows/outflows on filtered data
        Map<String, List<GoldLayer1>> grouped = groupByCashFlow(filteredData);
        List<GoldLayer1> inflows = grouped.getOrDefault("inflow", List.of());
        List<GoldLayer1> outflows = grouped.getOrDefault("outflow", List.of());

        double totalInflow = calculateTotal(inflows);
        double totalOutflow = calculateTotal(outflows);

        response.setTotalInflows(totalInflow);
        response.setTotalOutflows(totalOutflow);
        response.setNetCashFlow(OPENING_BALANCE + totalInflow - totalOutflow);
        response.setTotalCashPosition(totalInflow);  // Adjust as needed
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
        // Create a sample PredictionResponse DTO
        int nextId = 1;  // default
        OptionalInt maxIdOpt = allData.stream()
                .mapToInt(txn -> Math.toIntExact(txn.getId()))  // Assuming GoldLayer1 has getId()
                .max();

        if (maxIdOpt.isPresent()) {
            nextId = maxIdOpt.getAsInt() + 1;
        }

// 2. predictionHour — current hour string
        String predictionHour = LocalDateTime.now().toString();

        double netCashFlow = totalInflow - totalOutflow;

        double netCashFlowRounded = Math.round(netCashFlow * 100.0) / 100.0;

// 4. liquidityLevelStr — some calculation or placeholder
        double liquidityPercent = (netCashFlow / 10000.0) * 100; // Example: as % of opening balance 10,000
        String liquidityLevelStr = String.format("%.2f", liquidityPercent);

// 5. currency — pick first txn's currency or default "USD"
        String currency = allData.isEmpty() ? "USD" : Optional.ofNullable(allData.get(0).getCurrency()).orElse("USD");

// 6. trend — simple example: netCashFlow positive => "UP", negative => "DOWN", zero => "STABLE"
        String trend = netCashFlow > 0 ? "UP" : (netCashFlow < 0 ? "DOWN" : "STABLE");

// 7. thresholdLimitDirection — example: if liquidityPercent > threshold => "ABOVE", else "BELOW"
        double thresholdPercent = 80.0; // Example threshold
        String thresholdLimitDirection = liquidityPercent >= thresholdPercent ? "ABOVE" : "BELOW";

// 8. thresholdLimit — same as thresholdPercent for demo
        double thresholdLimit = thresholdPercent;

// 9. confidence — placeholder static or some function, say 85.5
        double confidence = 85.5;

// 10. createdAt — now as string
        String createdAt = LocalDateTime.now().toString();


        // Extract amounts as double stream
        DoubleSummaryStatistics stats = allData.stream()
                .mapToDouble(txn -> txn.getAmount().doubleValue())
                .summaryStatistics();

        double mean = stats.getAverage();

// Calculate variance
        double variance = allData.stream()
                .mapToDouble(txn -> {
                    double diff = txn.getAmount().doubleValue() - mean;
                    return diff * diff;
                })
                .average()
                .orElse(0.0);

// Standard deviation = volatility
        double volatility = Math.sqrt(variance);

// Round volatility for output, e.g., to int
        int volatilityRounded = (int) Math.round(volatility);

// Now populate PredictionResponse DTO dynamically:
        overviewResponseDto.PredictionResponse prediction = new overviewResponseDto.PredictionResponse();

        prediction.setId(nextId);
        prediction.setPredictionHour(predictionHour);
        prediction.setNetCashflow(netCashFlowRounded);
        prediction.setLiquidityLevel(liquidityLevelStr);
        prediction.setCurrency(currency);
        prediction.setVolatility(volatilityRounded);
        prediction.setThresholdLimit(thresholdLimit);
        prediction.setConfidence(confidence);
        prediction.setCreatedAt(createdAt);

// Add prediction to response
        response.setPredictionResponse(List.of(prediction));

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
        if (txns == null || txns.isEmpty()) {
            System.out.println("Empty or null transactions list");
            return 0.0;
        }
        return txns.stream()
                .filter(txn -> txn.getAmount() != null)
                .peek(txn -> System.out.println("Amount: " + txn.getAmount()))
                .mapToDouble(txn -> txn.getAmount().doubleValue())
                .sum();
    }

    List<overviewResponseDto.InflowGroup> inflowGroups = new ArrayList<>();

    private overviewResponseDto.CashInflows buildInflowDto(List<GoldLayer1> inflows) {
        boolean filterByToday = true;  // toggle this as needed

        Stream<GoldLayer1> stream = inflows.stream();
        if (filterByToday) {
            stream = stream.filter(txn -> txn.getCredtm() != null &&
                    txn.getCredtm().toLocalDate().isEqual(LocalDate.now()));
        }
        List<GoldLayer1> filteredInflows = stream.collect(Collectors.toList());

        Map<String, Double> inflowByHour = filteredInflows.stream()
                .collect(Collectors.groupingBy(
                        txn -> txn.getCredtm().toLocalTime().truncatedTo(ChronoUnit.HOURS).toString().substring(0, 5),
                        Collectors.summingDouble(txn -> txn.getAmount().doubleValue())
                ));

        Map<String, Map<String, Double>> inflowMap = new HashMap<>();
        double totalInflow = 0.0;

        for (GoldLayer1 txn : filteredInflows) {
            double amount = txn.getAmount().doubleValue();
            totalInflow += amount;

            String inflowType = txn.getOutflowType();
            String paymentSystem = txn.getPaymentSystem();
            if (inflowType == null || paymentSystem == null) continue;

            inflowMap
                    .computeIfAbsent(inflowType.toLowerCase(), k -> new HashMap<>())
                    .merge(paymentSystem.toUpperCase(), amount, Double::sum);
        }

        List<overviewResponseDto.InflowGroup> inflowGroups = new ArrayList<>();

        for (Map.Entry<String, Map<String, Double>> entry : inflowMap.entrySet()) {
            String inflowType = entry.getKey();
            Map<String, Double> paymentMap = entry.getValue();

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



    overviewResponseDto.CashInflows inflowDto = new overviewResponseDto.CashInflows();
    inflowDto.setTotalAmount(totalInflow);
    inflowDto.setHourlyInflows(inflowByHour);
    inflowDto.setInflowGroups(inflowGroups);
    return inflowDto;
}

private overviewResponseDto.CashOutflows buildOutflowDto(List<GoldLayer1> outflows, List<GoldLayer1> allData) {
// Flag to toggle filtering by today's date
    boolean filterByToday = true;

// Filter allData by today's date if filterByToday is true
    Stream<GoldLayer1> dataStream = allData.stream();
    if (filterByToday) {
        dataStream = dataStream.filter(txn -> txn.getCredtm() != null &&
                txn.getCredtm().toLocalDate().isEqual(LocalDate.now()));
    }
    List<GoldLayer1> filteredData = dataStream.collect(Collectors.toList());

// Calculate outflow by hour from filtered outflows only
    Map<String, Double> outflowByHour = filteredData.stream()
            .filter(txn -> "outflow".equalsIgnoreCase(txn.getCashFlow()))
            .collect(Collectors.groupingBy(
                    txn -> txn.getCredtm().toLocalTime().truncatedTo(ChronoUnit.HOURS).toString().substring(0, 5),
                    Collectors.summingDouble(txn -> txn.getAmount().doubleValue())
            ));

    Map<String, Map<String, double[]>> outflowMap = new HashMap<>();

    overviewResponseDto.HourlyCashFlow hourly = new overviewResponseDto.HourlyCashFlow();


    for (GoldLayer1 txn : filteredData) {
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
        // Define market open and close times in Eastern Time
        LocalTime marketOpen = LocalTime.of(9, 30);   // 9:30 AM ET
        LocalTime marketClose = LocalTime.of(16, 0);  // 4:00 PM ET

        // Get current time in Eastern Time (handles DST automatically)
        ZonedDateTime nowET = ZonedDateTime.now(ZoneId.of("America/New_York"));
        LocalTime now = nowET.toLocalTime();

        // Format open and close times in UTC ISO format
        ZonedDateTime openET = nowET.with(marketOpen);
        ZonedDateTime closeET = nowET.with(marketClose);
        ZonedDateTime openUTC = openET.withZoneSameInstant(ZoneOffset.UTC);
        ZonedDateTime closeUTC = closeET.withZoneSameInstant(ZoneOffset.UTC);

        overviewResponseDto.MarketHours hours = new overviewResponseDto.MarketHours();
        hours.setOpenTime(openUTC.toLocalTime().toString() + "Z");
        hours.setCloseTime(closeUTC.toLocalTime().toString() + "Z");

        boolean isOpen = !now.isBefore(marketOpen) && !now.isAfter(marketClose);
        hours.setOpen(isOpen);


        if (isOpen) {
            Duration elapsed = Duration.between(marketOpen, now);
            Duration remaining = Duration.between(now, marketClose);

            // Ensure durations are not negative (defensive programming)
            elapsed = elapsed.isNegative() ? Duration.ZERO : elapsed;
            remaining = remaining.isNegative() ? Duration.ZERO : remaining;

            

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
        long absSeconds = Math.abs(seconds);
        long hours = absSeconds / 3600;
        long minutes = (absSeconds % 3600) / 60;
        long secs = absSeconds % 60;

        return String.format("%02d:%02d:%02d", hours, minutes, secs);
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
    List<GoldLayer1> allData = goldLayer1Repo.findAll();  // Ideally filter by date at DB level

    overviewResponseDto response = new overviewResponseDto();
    response.setTimestamp(OffsetDateTime.now().toString());

    // Toggle this flag to enable or disable filtering by today's date
    boolean filterByToday = false;

    Stream<GoldLayer1> stream = allData.stream();

    if (filterByToday) {
        stream = stream.filter(txn -> txn.getCredtm() != null &&
                txn.getCredtm().toLocalDate().isEqual(LocalDate.now()));
    }

    // Group by "inflow" / "outflow"
    Map<String, List<GoldLayer1>> grouped = stream.collect(
            Collectors.groupingBy(txn -> txn.getCashFlow().toLowerCase())
    );

    List<GoldLayer1> inflows = grouped.getOrDefault("inflow", List.of());
    List<GoldLayer1> outflows = grouped.getOrDefault("outflow", List.of());

    double totalInflow = inflows.stream()
            .mapToDouble(txn -> txn.getAmount().doubleValue())
            .sum();

    double totalOutflow = outflows.stream()
            .mapToDouble(txn -> txn.getAmount().doubleValue())
            .sum();

    double netCashFlow = totalInflow - totalOutflow;

    // Replace this with dynamic value if needed
    double OPENING_BALANCE = 10000.0;

    // Populate response DTO
    response.setTotalInflows(totalInflow);
    response.setTotalOutflows(totalOutflow);
    response.setNetCashFlow(OPENING_BALANCE + netCashFlow);
    response.setTotalCashPosition(totalInflow);

    // Hourly inflows
Map<String, Double> inflowByHour = inflows.stream()
        .collect(Collectors.groupingBy(
                txn -> txn.getCredtm().toLocalTime().truncatedTo(ChronoUnit.HOURS).toString().substring(0, 5),
                Collectors.summingDouble(txn -> txn.getAmount().doubleValue())
        ));

// double totalInflow = 0.0;
Map<String, Map<String, Double>> inflowMap = new HashMap<>();

    for (GoldLayer1 txn : allData) {
        if (filterByToday) {
            if (txn.getCredtm() == null ||
                    !txn.getCredtm().toLocalDate().isEqual(LocalDate.now())) {
                continue;  // Skip non-today transactions
            }
        }

        String flow = txn.getCashFlow();
        double amount = txn.getAmount().doubleValue();

        if ("inflow".equalsIgnoreCase(flow)) {
            totalInflow += amount;

            String inflowType = txn.getOutflowType(); // Or use the correct field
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
        // Add date filter here
        if (filterByToday) {
            if (txn.getCredtm() == null ||
                    !txn.getCredtm().toLocalDate().isEqual(LocalDate.now())) {
                continue;  // Skip transactions not from today
            }
        }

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
                        if (v == null) return new double[]{amount, 1}; // amount & count=1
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
    // Define market open and close times in Eastern Time
    LocalTime marketOpen = LocalTime.of(9, 30);   // 9:30 AM ET
    LocalTime marketClose = LocalTime.of(16, 0);  // 4:00 PM ET

    // Get current time in Eastern Time (handles DST automatically)
    ZonedDateTime nowET = ZonedDateTime.now(ZoneId.of("America/New_York"));
    LocalTime now = nowET.toLocalTime();

    // Convert market times to ZonedDateTime in ET
    ZonedDateTime openET = nowET.with(marketOpen);
    ZonedDateTime closeET = nowET.with(marketClose);

    // Convert market times to UTC for output
    String openTimeUTC = openET.withZoneSameInstant(ZoneOffset.UTC).toLocalTime().toString() + "Z";
    String closeTimeUTC = closeET.withZoneSameInstant(ZoneOffset.UTC).toLocalTime().toString() + "Z";

    boolean isOpen = !now.isBefore(marketOpen) && !now.isAfter(marketClose);

    String timeElapsed = "00:00:00";
    String timeRemaining = "00:00:00";

    if (isOpen) {
        Duration elapsed = Duration.between(marketOpen, now);
        Duration remaining = Duration.between(now, marketClose);

        timeElapsed = formatDuration(elapsed);
        timeRemaining = formatDuration(remaining);
    }

    // Build and assign market hours DTO
    overviewResponseDto.MarketHours hours = new overviewResponseDto.MarketHours();
    hours.setOpen(isOpen);
    hours.setOpenTime(openTimeUTC);
    hours.setCloseTime(closeTimeUTC);
    hours.setTimeElapsed(timeElapsed);
    hours.setTimeRemaining(timeRemaining);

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

    // Create a sample PredictionResponse DTO
    int nextId = 1;  // default
    OptionalInt maxIdOpt = allData.stream()
            .mapToInt(txn -> Math.toIntExact(txn.getId()))  // Assuming GoldLayer1 has getId()
            .max();

    if (maxIdOpt.isPresent()) {
        nextId = maxIdOpt.getAsInt() + 1;
    }

// 2. predictionHour — current hour string
    String predictionHour = LocalDateTime.now().toString();


    double netCashFlowRounded = Math.round(netCashFlow * 100.0) / 100.0;

// 4. liquidityLevelStr — some calculation or placeholder
    double liquidityPercent = (netCashFlow / 10000.0) * 100; // Example: as % of opening balance 10,000
    String liquidityLevelStr = String.format("%.2f", liquidityPercent);

// 5. currency — pick first txn's currency or default "USD"
    String currency = allData.isEmpty() ? "USD" : Optional.ofNullable(allData.get(0).getCurrency()).orElse("USD");

// 6. trend — simple example: netCashFlow positive => "UP", negative => "DOWN", zero => "STABLE"
    String trend = netCashFlow > 0 ? "UP" : (netCashFlow < 0 ? "DOWN" : "STABLE");

// 7. thresholdLimitDirection — example: if liquidityPercent > threshold => "ABOVE", else "BELOW"
    double thresholdPercent = 80.0; // Example threshold
    String thresholdLimitDirection = liquidityPercent >= thresholdPercent ? "ABOVE" : "BELOW";

// 8. thresholdLimit — same as thresholdPercent for demo
    double thresholdLimit = thresholdPercent;

// 9. confidence — placeholder static or some function, say 85.5
    double confidence = 85.5;

// 10. createdAt — now as string
    String createdAt = LocalDateTime.now().toString();


    // Extract amounts as double stream
    DoubleSummaryStatistics stats = allData.stream()
            .mapToDouble(txn -> txn.getAmount().doubleValue())
            .summaryStatistics();

    double mean = stats.getAverage();

// Calculate variance
    double variance = allData.stream()
            .mapToDouble(txn -> {
                double diff = txn.getAmount().doubleValue() - mean;
                return diff * diff;
            })
            .average()
            .orElse(0.0);

// Standard deviation = volatility
    double volatility = Math.sqrt(variance);

// Round volatility for output, e.g., to int
    int volatilityRounded = (int) Math.round(volatility);

// Now populate PredictionResponse DTO dynamically:
    overviewResponseDto.PredictionResponse prediction = new overviewResponseDto.PredictionResponse();

    prediction.setId(nextId);
    prediction.setPredictionHour(predictionHour);
    prediction.setNetCashflow(netCashFlowRounded);
    prediction.setLiquidityLevel(liquidityLevelStr);
    prediction.setCurrency(currency);
    prediction.setVolatility(volatilityRounded);
    prediction.setThresholdLimit(thresholdLimit);
    prediction.setConfidence(confidence);
    prediction.setCreatedAt(createdAt);

// Add prediction to response
    response.setPredictionResponse(List.of(prediction));

    return List.of(response);
}

}