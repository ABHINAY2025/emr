package com.fisec_sse.controller;

import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.repository.GoldLayer1Repo;
import com.fisec_sse.service.payment.PaymentValidationService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/validation")
public class ValidationController {

    @Autowired
    private PaymentValidationService paymentValidationService;

    @Autowired
    private GoldLayer1Repo goldLayer1Repo;

    // ===================================================
    // ✅ VALIDATE BY ID
    // ===================================================

    @PostMapping("/validate/{id}")
    public ResponseEntity<?> validateTransaction(@PathVariable Long id) {

        // 1️⃣ Fetch entity
        GoldLayer1 transaction = goldLayer1Repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        // 2️⃣ Run validation (NO DB call inside service)
        paymentValidationService.validateCreditTransfer(transaction);

        // 3️⃣ Save updated entity
        goldLayer1Repo.save(transaction);

        return ResponseEntity.ok("Transaction validated successfully");
    }
}