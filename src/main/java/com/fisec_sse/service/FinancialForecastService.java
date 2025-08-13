package com.fisec_sse.service;

import com.fisec_sse.dto.PredictionResponseDto;
import com.fisec_sse.dto.overviewResponseDto;
import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.entity.PredictionResponse;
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
    private PredictionRepository predictionRepository;


    private static final double THRESHOLD_LIMIT = 100000000.0;
    private static final double OPENING_BALANCE = 100000000.0;

    public Map<String, Object> summarizeAllFromDb() {
        return summarize();
    }

public Map<String, Object> summarize() {

// LocalDate today = LocalDate.now();
// LocalDateTime startOfDay = today.atStartOfDay();               // 2025-08-04T00:00:00
// LocalDateTime endOfDay = today.atTime(LocalTime.MAX);          // 2025-08-04T23:59:59.999999999

// List<GoldLayer1> filteredData = goldLayer1Repo.findByCredtmBetween(startOfDay, endOfDay);



ZoneId laZone = ZoneId.of("America/Los_Angeles");

// Current time in LA time zone
ZonedDateTime nowLA = ZonedDateTime.now(laZone);

// 24 hours ago in LA time zone
ZonedDateTime twentyFourHoursAgoLA = nowLA.minusHours(24);

// System.out.println("Current Time in LA: " + nowLA);
// System.out.println("24 Hours Ago in LA: " + twentyFourHoursAgoLA);

// Convert to LocalDateTime in server's zone (if DB stores without zone info)
LocalDateTime startTimeLocal = twentyFourHoursAgoLA
        .withZoneSameInstant(ZoneId.systemDefault())
        .toLocalDateTime();

LocalDateTime endTimeLocal = nowLA
        .withZoneSameInstant(ZoneId.systemDefault())
        .toLocalDateTime();

        // System.out.println("Start Time: " + startTimeLocal);
        // System.out.println("End Time: " + endTimeLocal);

// Query last 24 hours based on LA time zone
List<GoldLayer1> filteredData = goldLayer1Repo.findByCredtmBetween(startTimeLocal, endTimeLocal);




// // Current time
// LocalDateTime now = LocalDateTime.now();

// // 30 seconds before now
// LocalDateTime thirtySecondsAgo = now.minusSeconds(60);

// // Query data between (now - 30 sec) and now
// List<GoldLayer1> filteredData = goldLayer1Repo.findByCredtmBetween(thirtySecondsAgo, now);


        // // Optional filter flag
        // boolean filterByToday = true;

        // // Filter data by today's date if flag is true
        // Stream<GoldLayer1> filteredStream = allData.stream();
        // if (filterByToday) {
        //     filteredStream = filteredStream.filter(txn ->
        //             txn.getCredtm() != null && txn.getCredtm().toLocalDate().isEqual(LocalDate.now()));
        // }
        // List<GoldLayer1> filteredData = filteredStream.collect(Collectors.toList());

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
    overviewResponseDto.CashOutflows outflowDto = buildOutflowDto(outflows, filteredData);
    response.setCashOutflows(outflowDto);

    // Step 4: Market hours (can be static or dynamic)
    response.setMarketHours(buildMarketHours());

    // Step 5: Currency summary
    response.setCurrencies(buildCurrencySummary(inflows));

    // Step 6: Prediction placeholder
        Optional<PredictionResponse> latestPredictionOpt = predictionRepository.findTopByOrderByIdDesc();

        if (latestPredictionOpt.isPresent()) {
            PredictionResponse latest = latestPredictionOpt.get();

            PredictionResponseDto dto = new PredictionResponseDto();
            dto.setId(latest.getId());
            dto.setPredictionHour(latest.getPredictionHour());
            dto.setNetCashflow(latest.getNetCashflow());
            dto.setLiquidityLevel(latest.getLiquidityLevel());
            dto.setCurrency(latest.getCurrency());
            dto.setThresholdLimit(latest.getThresholdLimit());
            dto.setConfidence(latest.getConfidence());
            dto.setCreatedAt(latest.getCreatedAt());
            dto.setTrend(latest.getTrend());
            dto.setThresholdlimitdirection(latest.getThresholdLimitDirection());
            response.setPredictionResponse(List.of(dto));
        }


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
                .mapToDouble(txn -> txn.getAmount().doubleValue())
                .sum();
    }

    List<overviewResponseDto.InflowGroup> inflowGroups = new ArrayList<>();

    private overviewResponseDto.CashInflows buildInflowDto(List<GoldLayer1> inflows) {
        boolean filterByToday = false;  // toggle this as needed

        Stream<GoldLayer1> stream = inflows.stream();
        // if (filterByToday) {
        //     stream = stream.filter(txn -> txn.getCredtm() != null &&
        //             txn.getCredtm().toLocalDate().isEqual(LocalDate.now()));
        // }
        List<GoldLayer1> filteredInflows = stream.collect(Collectors.toList());

Map<String, Double> inflowByHour = new TreeMap<>(Comparator.reverseOrder());
inflowByHour.putAll(
    inflows.stream()
        .collect(Collectors.groupingBy(
            txn -> {
                LocalTime time = txn.getCredtm().toLocalTime();
                int hour = time.getHour();
                int minute = time.getMinute();
                int second = time.getSecond();
                int roundedSecond = (second < 30) ? 0 : 30;
                return String.format("%02d:%02d:%02d", hour, minute, roundedSecond);
            },
            Collectors.summingDouble(txn -> txn.getAmount().doubleValue())
        ))
);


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
//    if (filterByToday) {
//        dataStream = dataStream.filter(txn -> txn.getCredtm() != null &&
//                txn.getCredtm().toLocalDate().isEqual(LocalDate.now()));
//    }
    List<GoldLayer1> filteredData = dataStream.collect(Collectors.toList());

// Calculate outflow by hour from filtered outflows only
Map<String, Double> outflowByHour = new TreeMap<>(Comparator.reverseOrder());
outflowByHour.putAll(
    outflows.stream()
        .collect(Collectors.groupingBy(
            txn -> {
                LocalTime time = txn.getCredtm().toLocalTime();
                int hour = time.getHour();
                int minute = time.getMinute();
                int second = time.getSecond();
                int roundedSecond = (second < 30) ? 0 : 30;
                return String.format("%02d:%02d:%02d", hour, minute, roundedSecond);
            },
            Collectors.summingDouble(txn -> txn.getAmount().doubleValue())
        ))
);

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
    // LocalDate today = LocalDate.now();
    // LocalDateTime startOfDay = today.atStartOfDay();               // 2025-08-04T00:00:00
    // LocalDateTime endOfDay = today.atTime(LocalTime.MAX);          // 2025-08-04T23:59:59.999999999

    // List<GoldLayer1> allData = goldLayer1Repo.findByCredtmBetween(startOfDay, endOfDay);
    
ZoneId laZone = ZoneId.of("America/Los_Angeles");

// Current time in LA time zone
ZonedDateTime nowLA = ZonedDateTime.now(laZone);

// 24 hours ago in LA time zone
ZonedDateTime twentyFourHoursAgoLA = nowLA.minusHours(24);

// System.out.println("Current Time in LA: " + nowLA);
// System.out.println("24 Hours Ago in LA: " + twentyFourHoursAgoLA);

// Convert to LocalDateTime in server's zone (if DB stores without zone info)
LocalDateTime startTimeLocal = twentyFourHoursAgoLA
        .withZoneSameInstant(ZoneId.systemDefault())
        .toLocalDateTime();

LocalDateTime endTimeLocal = nowLA
        .withZoneSameInstant(ZoneId.systemDefault())
        .toLocalDateTime();

        // System.out.println("Start Time: " + startTimeLocal);
        // System.out.println("End Time: " + endTimeLocal);

// Query last 24 hours based on LA time zone
List<GoldLayer1> allData = goldLayer1Repo.findByCredtmBetween(startTimeLocal, endTimeLocal);

    overviewResponseDto response = new overviewResponseDto();
    response.setTimestamp(OffsetDateTime.now().toString());

    // Toggle this flag to enable or disable filtering by today's date
    boolean filterByToday = false;

    Stream<GoldLayer1> stream = allData.stream();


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
Map<String, Double> inflowByHour = new TreeMap<>(Comparator.reverseOrder());
inflowByHour.putAll(
    inflows.stream()
        .collect(Collectors.groupingBy(
            txn -> {
                LocalTime time = txn.getCredtm().toLocalTime();
                int hour = time.getHour();
                int minute = time.getMinute();
                int second = time.getSecond();
                int roundedSecond = (second < 30) ? 0 : 30;
                return String.format("%02d:%02d:%02d", hour, minute, roundedSecond);
            },
            Collectors.summingDouble(txn -> txn.getAmount().doubleValue())
        ))
);

// double totalInflow = 0.0;
Map<String, Map<String, Double>> inflowMap = new HashMap<>();

    for (GoldLayer1 txn : allData) {
        if (filterByToday) {
//            if (txn.getCredtm() == null ||
//                    !txn.getCredtm().toLocalDate().isEqual(LocalDate.now())) {
//                continue;  // Skip non-today transactions
//            }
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
Map<String, Double> outflowByHour = new TreeMap<>(Comparator.reverseOrder());
outflowByHour.putAll(
    outflows.stream()
        .collect(Collectors.groupingBy(
            txn -> {
                LocalTime time = txn.getCredtm().toLocalTime();
                int hour = time.getHour();
                int minute = time.getMinute();
                int second = time.getSecond();
                int roundedSecond = (second < 30) ? 0 : 30;
                return String.format("%02d:%02d:%02d", hour, minute, roundedSecond);
            },
            Collectors.summingDouble(txn -> txn.getAmount().doubleValue())
        ))
);


                overviewResponseDto.HourlyCashFlow hourly = new overviewResponseDto.HourlyCashFlow();

                double inflowTotal = 0.0;
                double outflowTotal = 0.0;

                // Map structure: outflowType -> (paymentSystem -> amount)
                Map<String, Map<String, double[]>> outflowMap = new HashMap<>();

    for (GoldLayer1 txn : allData) {
        // Add date filter here
        if (filterByToday) {
//            if (txn.getCredtm() == null ||
//                    !txn.getCredtm().toLocalDate().isEqual(LocalDate.now())) {
//                continue;  // Skip transactions not from today
//            }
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




// Fetch the latest prediction entry


    Optional<PredictionResponse> latestPredictionOpt = predictionRepository.findTopByOrderByIdDesc();

    if (latestPredictionOpt.isPresent()) {
        PredictionResponse latest = latestPredictionOpt.get();

        PredictionResponseDto dto = new PredictionResponseDto();
        dto.setId(latest.getId());
        dto.setPredictionHour(latest.getPredictionHour());
        dto.setNetCashflow(latest.getNetCashflow());
        dto.setLiquidityLevel(latest.getLiquidityLevel());
        dto.setCurrency(latest.getCurrency());
        dto.setThresholdLimit(latest.getThresholdLimit());
        dto.setConfidence(latest.getConfidence());
        dto.setCreatedAt(latest.getCreatedAt());
        dto.setTrend(latest.getTrend());
        dto.setThresholdlimitdirection(latest.getThresholdLimitDirection());
        response.setPredictionResponse(List.of(dto));
    }

    return List.of(response);
}

}