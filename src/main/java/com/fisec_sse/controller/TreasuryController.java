package com.fisec_sse.controller;

import com.fisec_sse.dto.TreasuryDTOs;
import com.fisec_sse.dto.TreasuryDTOs.CashPoolingDTO;
import com.fisec_sse.dto.TreasuryDTOs.CashSweepDTO;
import com.fisec_sse.dto.TreasuryDTOs.ReserveDTO;
import com.fisec_sse.service.TreasuryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/treasury")
@RequiredArgsConstructor
public class TreasuryController {

    private final TreasuryService treasuryService;

    @GetMapping("/pools")
    public ResponseEntity<List<CashPoolingDTO>> getCashPools() {
        List<CashPoolingDTO> data = treasuryService.getCashPoolingSummary();
        return data.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(data);
    }

    @GetMapping("/sweeps")
    public ResponseEntity<List<CashSweepDTO>> getCashSweeps() {
        List<CashSweepDTO> data = treasuryService.getCashSweepSummary();
        return data.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(data);
    }

    @GetMapping("/reserves")
    public ResponseEntity<List<ReserveDTO>> getReserves() {
        List<ReserveDTO> data = treasuryService.getReserveSummary();
        return data.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(data);
    }

    @GetMapping("/cashflows")
    public ResponseEntity<List<TreasuryDTOs.TransactionViewDTO>> getTransactions() {
        List<TreasuryDTOs.TransactionViewDTO> data = treasuryService.getTransactionView();
        return data.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(data);
    }
}
