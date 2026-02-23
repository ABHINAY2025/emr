package com.fisec_sse.service;

import com.fisec_sse.dto.CounterpartyPositionDTO;
import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.entity.TransactionStatus;
import com.fisec_sse.repository.GoldLayer1Repo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CounterpartyService {

    @Autowired
    private GoldLayer1Repo goldLayer1Repo;

    public Map<String, CounterpartyPositionDTO> getCounterpartyPositions() {

        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);

        List<GoldLayer1> records =
                goldLayer1Repo.findByCredtmBetween(startOfDay, endOfDay);

        Map<String, List<GoldLayer1>> grouped =
                records.stream()
                        .collect(Collectors.groupingBy(
                                GoldLayer1::getCdtrName));

        List<Map.Entry<String, CounterpartyPositionDTO>> dtoList =
                grouped.entrySet().stream()
                        .map(entry -> {

                            String counterparty = entry.getKey();
                            List<GoldLayer1> txns = entry.getValue();

                            double inflow = txns.stream()
                                    .filter(tx -> "inflow"
                                            .equalsIgnoreCase(
                                                    tx.getCashFlow()))
                                    .mapToDouble(tx ->
                                            tx.getAmount() != null ?
                                                    tx.getAmount().doubleValue()
                                                    : 0.0)
                                    .sum();

                            double outflow = txns.stream()
                                    .filter(tx -> "outflow"
                                            .equalsIgnoreCase(
                                                    tx.getCashFlow()))
                                    .mapToDouble(tx ->
                                            tx.getAmount() != null ?
                                                    tx.getAmount().doubleValue()
                                                    : 0.0)
                                    .sum();

                            double net = inflow - outflow;

                            ZonedDateTime latestTime = txns.stream()
                                    .map(GoldLayer1::getCredtm)
                                    .filter(Objects::nonNull)
                                    .map(ldt ->
                                            ldt.atZone(
                                                    ZoneId.systemDefault()))
                                    .max(ZonedDateTime::compareTo)
                                    .orElse(null);

                            TransactionStatus statusEnum =
                                    txns.stream()
                                            .filter(tx ->
                                                    tx.getStatus() != null)
                                            .max(Comparator.comparing(
                                                    GoldLayer1::getCredtm))
                                            .map(GoldLayer1::getStatus)
                                            .orElse(
                                                    TransactionStatus
                                                            .IN_PROGRESS);

                            String status = statusEnum.name();

                            CounterpartyPositionDTO dto =
                                    new CounterpartyPositionDTO(
                                            counterparty,
                                            status,
                                            inflow,
                                            outflow,
                                            net,
                                            latestTime
                                    );

                            return Map.entry(counterparty, dto);
                        })
                        .sorted((a, b) ->
                                Double.compare(
                                        b.getValue().getNetPosition(),
                                        a.getValue().getNetPosition()))
                        .limit(10)
                        .collect(Collectors.toList());

        Map<String, CounterpartyPositionDTO> result =
                new LinkedHashMap<>();

        dtoList.forEach(e ->
                result.put(e.getKey(), e.getValue()));

        return result;
    }

    // --------------------------------------------------
    // Activate Counterparty
    // --------------------------------------------------

    public Map<String, Object> activateCounterparty(
            String counterpartyName) {

        List<GoldLayer1> records =
                goldLayer1Repo.findByCdtrName(counterpartyName);

        if (records.isEmpty()) {
            throw new IllegalArgumentException(
                    "Counterparty not found: " + counterpartyName);
        }

        TransactionStatus previousStatus =
                records.get(0).getStatus();

        TransactionStatus newStatus =
                TransactionStatus.VALIDATED;

        records.forEach(r -> r.setStatus(newStatus));
        goldLayer1Repo.saveAll(records);

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put("success", true);
        response.put("message",
                "Counterparty activated successfully");
        response.put("counterpartyName", counterpartyName);
        response.put("previousStatus",
                previousStatus != null ?
                        previousStatus.name() : null);
        response.put("newStatus",
                newStatus.name());
        response.put("timestamp",
                ZonedDateTime.now());

        return response;
    }

    // --------------------------------------------------
    // Deactivate Counterparty
    // --------------------------------------------------

    public Map<String, Object> deactivateCounterparty(
            String counterpartyName) {

        List<GoldLayer1> records =
                goldLayer1Repo.findByCdtrName(counterpartyName);

        if (records.isEmpty()) {
            throw new IllegalArgumentException(
                    "Counterparty not found: " + counterpartyName);
        }

        TransactionStatus previousStatus =
                records.get(0).getStatus();

        TransactionStatus newStatus =
                TransactionStatus.REJECTED;

        records.forEach(r -> r.setStatus(newStatus));
        goldLayer1Repo.saveAll(records);

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put("success", true);
        response.put("message",
                "Counterparty deactivated successfully");
        response.put("counterpartyName",
                counterpartyName);
        response.put("previousStatus",
                previousStatus != null ?
                        previousStatus.name() : null);
        response.put("newStatus",
                newStatus.name());
        response.put("timestamp",
                ZonedDateTime.now());

        return response;
    }
}
