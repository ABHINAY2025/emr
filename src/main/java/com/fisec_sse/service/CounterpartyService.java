package com.fisec_sse.service;

import com.fisec_sse.dto.CounterpartyPositionDTO;
import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.repository.GoldLayer1Repo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CounterpartyService {

    @Autowired
    private GoldLayer1Repo goldLayer1Repo;

    public Map<String, CounterpartyPositionDTO> getCounterpartyPositions() {
        // List<GoldLayer1> records = goldLayer1Repo.findAll();

        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();               // 2025-08-04T00:00:00
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);          // 2025-08-04T23:59:59.999999999

        List<GoldLayer1> records = goldLayer1Repo.findByCredtmBetween(startOfDay, endOfDay);

        // Group by counterparty name (cdtrName used here)
        Map<String, List<GoldLayer1>> groupedByCounterparty =
                records.stream().collect(Collectors.groupingBy(GoldLayer1::getCdtrName));

        // Convert to DTO, sort by net, limit to top 20
        List<Map.Entry<String, CounterpartyPositionDTO>> dtoList = groupedByCounterparty.entrySet().stream()
                .map(entry -> {
                    String counterparty = entry.getKey();
                    List<GoldLayer1> txns = entry.getValue();

                    double inflow = txns.stream()
                            .filter(tx -> "inflow".equalsIgnoreCase(tx.getCashFlow()))
                            .mapToDouble(tx -> tx.getAmount() != null ? tx.getAmount().doubleValue() : 0.0)
                            .sum();

                    double outflow = txns.stream()
                            .filter(tx -> "outflow".equalsIgnoreCase(tx.getCashFlow()))
                            .mapToDouble(tx -> tx.getAmount() != null ? tx.getAmount().doubleValue() : 0.0)
                            .sum();

                    double net = inflow - outflow;

                    ZonedDateTime latestTime = txns.stream()
                            .map(GoldLayer1::getCredtm)
                            .filter(Objects::nonNull)
                            .map(ldt -> ldt.atZone(ZoneId.systemDefault()))
                            .max(ZonedDateTime::compareTo)
                            .orElse(null);

                    String status = txns.stream()
                            .filter(tx -> tx.getStatus() != null && !tx.getStatus().isEmpty())
                            .max(Comparator.comparing(GoldLayer1::getCredtm))
                            .map(GoldLayer1::getStatus)
                            .orElse("Inactive");

                    CounterpartyPositionDTO dto = new CounterpartyPositionDTO(
                            counterparty,
                            status,
                            inflow,
                            outflow,
                            net,
                            latestTime
                    );

                    return Map.entry(counterparty, dto);
                })
                .sorted((e1, e2) -> Double.compare(e2.getValue().getNetPosition(), e1.getValue().getNetPosition())) // sort by net descending
                // .limit(20)
                .collect(Collectors.toList());

        // Build final result map
        Map<String, CounterpartyPositionDTO> result = new LinkedHashMap<>();
        dtoList.forEach(entry -> result.put(entry.getKey(), entry.getValue()));

        return result;
    }


    public Map<String, Object> activateCounterparty(String counterpartyName) {
        List<GoldLayer1> records = goldLayer1Repo.findByCdtrName(counterpartyName);

        if (records.isEmpty()) {
            throw new IllegalArgumentException("Counterparty not found: " + counterpartyName);
        }

        String previousStatus = records.get(0).getStatus(); // assumes consistent status
        String newStatus = "Active";

        // Update status in each record
        for (GoldLayer1 record : records) {
            record.setStatus(newStatus);
        }
        goldLayer1Repo.saveAll(records);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("message", "Counterparty activated successfully");
        response.put("counterpartyName", counterpartyName);
        response.put("previousStatus", previousStatus);
        response.put("newStatus", newStatus);
        response.put("timestamp", ZonedDateTime.now());

        return response;
    }

    public Map<String, Object> deactivateCounterparty(String counterpartyName) {
        List<GoldLayer1> records = goldLayer1Repo.findByCdtrName(counterpartyName);

        if (records.isEmpty()) {
            throw new IllegalArgumentException("Counterparty not found: " + counterpartyName);
        }

        String previousStatus = records.get(0).getStatus(); // assuming all rows have the same status
        String newStatus = "Inactive";

        for (GoldLayer1 record : records) {
            record.setStatus(newStatus);
        }
        goldLayer1Repo.saveAll(records);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("message", "Counterparty deactivated successfully");
        response.put("counterpartyName", counterpartyName);
        response.put("previousStatus", previousStatus);
        response.put("newStatus", newStatus);
        response.put("timestamp", ZonedDateTime.now());

        return response;
    }

}
