package com.fisec_sse.service;

import com.fisec_sse.dto.TreasuryDTOs;
import com.fisec_sse.dto.TreasuryDTOs.CashPoolingDTO;
import com.fisec_sse.dto.TreasuryDTOs.CashSweepDTO;
import com.fisec_sse.dto.TreasuryDTOs.ReserveDTO;
import com.fisec_sse.repository.GoldLayer1Repo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

@Service
public class TreasuryService {

    private final GoldLayer1Repo repository;

    @Autowired
    public TreasuryService(GoldLayer1Repo repository) {
        this.repository = repository;
    }

    /**
     * 🏦 CASH POOLING SUMMARY SERVICE
     * Returns a list of cash pooling summaries with inflow/outflow/net flow and last updated time.
     */
    public List<CashPoolingDTO> getCashPoolingSummary() {
        List<Map<String, Object>> results = repository.findCashPoolingSummary();

        return results.stream()
                .map(row -> new CashPoolingDTO(
                        (String) row.get("masteraccount"),
                        (String) row.get("currency"),
                        getDouble(row.get("balance")),
                        getDouble(row.get("totalinflow")),
                        getDouble(row.get("totaloutflow")),
                        getDouble(row.get("netcashflow")),
                        (String) row.get("status"),
                        getTimestamp(row.get("lastupdated"))
                ))
                .toList();
    }

    /**
     * 🔁 CASH SWEEP SUMMARY SERVICE
     * Returns sweep direction, inflow/outflow totals, net cash movement and last sweep date.
     */
    public List<CashSweepDTO> getCashSweepSummary() {
        List<Map<String, Object>> results = repository.findCashSweepSummary();

        return results.stream()
                .map(row -> new CashSweepDTO(
                        (String) row.get("masteraccount"),
                        (String) row.get("currency"),
                        (String) row.get("sweepdirection"),
                        getDouble(row.get("totalinflow")),
                        getDouble(row.get("totaloutflow")),
                        getDouble(row.get("netflow")),
                        (String) row.get("status"),
                        getTimestamp(row.get("lastsweepdate"))
                ))
                .toList();
    }

    /**
     * 💰 RESERVE SUMMARY SERVICE
     * Returns total reserved amount, cash flow details, and latest transaction timestamp.
     */
    public List<ReserveDTO> getReserveSummary() {
        List<Map<String, Object>> results = repository.findReserveSummary();

        return results.stream()
                .map(row -> new ReserveDTO(
                        (String) row.get("masteraccount"),
                        (String) row.get("currency"),
                        getDouble(row.get("reservedamount")),
                        getDouble(row.get("totalinflow")),
                        getDouble(row.get("totaloutflow")),
                        getDouble(row.get("netcashflow")),
                        (String) row.get("status"),
                        getTimestamp(row.get("lastupdated"))
                ))
                .toList();
    }

    public List<TreasuryDTOs.TransactionViewDTO> getTransactionView() {
        List<Map<String, Object>> results = repository.fetchTransactionView();

        return results.stream()
                .map(row -> new TreasuryDTOs.TransactionViewDTO(
                        (String) row.get("msgid"),
                        (String) row.get("debtorname"),
                        (String) row.get("creditorname"),
                        (String) row.get("clearingnetwork"),
                        (String) row.get("cashflow"),
                        (String) row.get("status"),
                        row.get("settlementdate") != null
                                ? ((Timestamp) row.get("settlementdate")).toLocalDateTime()
                                : null
                ))
                .toList();
    }


    // =====================================================
    // 🔧 HELPER METHODS
    // =====================================================

    /**
     * Converts object to Double safely.
     */
    private Double getDouble(Object obj) {
        return obj instanceof Number ? ((Number) obj).doubleValue() : 0.0;
    }

    /**
     * Converts SQL Timestamp to LocalDateTime safely.
     */
    private java.time.LocalDateTime getTimestamp(Object obj) {
        return obj instanceof Timestamp ? ((Timestamp) obj).toLocalDateTime() : null;
    }
}
