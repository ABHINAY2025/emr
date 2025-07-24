package com.fisec_sse.service;

import com.fisec_sse.dto.CounterpartyPositionDTO;
import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.repository.GoldLayer1Repo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CounterpartyService {

    @Autowired
    private GoldLayer1Repo goldLayer1Repo;

    public Map<String, CounterpartyPositionDTO> getCounterpartyPositions() {
        List<GoldLayer1> records = goldLayer1Repo.findAll();

        // Group by counterparty name — you can choose dbtrName or cdtrName based on your logic
        Map<String, List<GoldLayer1>> groupedByCounterparty =
                records.stream().collect(Collectors.groupingBy(GoldLayer1::getCdtrName)); // or getDbtrName()

        Map<String, CounterpartyPositionDTO> result = new LinkedHashMap<>();

        for (Map.Entry<String, List<GoldLayer1>> entry : groupedByCounterparty.entrySet()) {
            String counterparty = entry.getKey();
            List<GoldLayer1> txns = entry.getValue();

            double inflow = txns.stream()
                    .filter(tx -> "inflow".equalsIgnoreCase(tx.getCashFlow()))
                    .map(tx -> tx.getAmount() != null ? tx.getAmount().doubleValue() : 0.0)
                    .reduce(0.0, Double::sum);

            double outflow = txns.stream()
                    .filter(tx -> "outflow".equalsIgnoreCase(tx.getCashFlow()))
                    .map(tx -> tx.getAmount() != null ? tx.getAmount().doubleValue() : 0.0)
                    .reduce(0.0, Double::sum);

            double net = inflow - outflow;

            ZonedDateTime latestTime = txns.stream()
                    .map(GoldLayer1::getCredtm)
                    .filter(Objects::nonNull)
                    .map(ldt -> ldt.atZone(ZoneId.systemDefault()))
                    .max(ZonedDateTime::compareTo)
                    .orElse(null);

            List<CounterpartyPositionDTO.TransactionDTO> txDtos = txns.stream()
                    .map(tx -> new CounterpartyPositionDTO.TransactionDTO(
                            tx.getMsgId(),
                            tx.getCashFlow(),
                            tx.getAmount() != null ? tx.getAmount().doubleValue() : 0.0,
                            tx.getCredtm() != null ? tx.getCredtm().atZone(ZoneId.systemDefault()) : null,
                            tx.getRmtInfUstrd() != null ? tx.getRmtInfUstrd() : "N/A"
                    )).collect(Collectors.toList());

            // Static or example values, ideally fetched from a config/db in real-world
            // Set a static or dynamic exposure limit
            double exposureLimit = 500000.0; // ideally from DB or config

            // Current exposure based on inflow transactions only
            double currentExposure = txDtos.stream()
                    .filter(tx -> "inflow".equalsIgnoreCase(tx.getType()))
                    .mapToDouble(CounterpartyPositionDTO.TransactionDTO::getAmount)
                    .sum();

            // Utilization percentage
            double utilization = (exposureLimit != 0.0)
                    ? (currentExposure / exposureLimit) * 100
                    : 0.0;

            // Dummy risk rating and status logic
            String riskRating = "A"; // Replace with logic or DB data
            // Determine status dynamically, e.g. from the latest transaction record's status
            String status = txns.stream()
                    .filter(tx -> tx.getStatus() != null && !tx.getStatus().isEmpty())
                    .max(Comparator.comparing(GoldLayer1::getCredtm))
                    .map(GoldLayer1::getStatus)
                    .orElse("Inactive");  // fallback


            CounterpartyPositionDTO dto = new CounterpartyPositionDTO(
                    counterparty,
                    status,
                    inflow,
                    outflow,
                    net,
                    txns.get(0).getCurrency(),
                    riskRating,
                    latestTime,
                    exposureLimit,
                    currentExposure,
                    utilization,
                    txDtos
            );

            result.put(counterparty, dto);
        }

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
