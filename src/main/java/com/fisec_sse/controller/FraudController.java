package com.fisec_sse.controller;

import com.fisec_sse.dto.fraud.FraudDecisionRequest;
import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.service.fraud.FraudDecisionService;
import com.fisec_sse.service.fraud.FraudService;
import com.fisec_sse.service.fraud.FraudSseService;
import com.fisec_sse.service.payment.PaymentValidationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

@RestController
@RequestMapping("/api/fraud")
public class FraudController {

    @Autowired
    private FraudService fraudService;

    @Autowired
    private FraudSseService fraudSseService;

    @Autowired
    private FraudDecisionService fraudDecisionService;

    @Autowired
    private PaymentValidationService paymentValidationService;

    // ============================================================
    // 🔥 GET EXISTING SUSPICIOUS TRANSACTIONS
    // ============================================================
    @GetMapping("/pending")
    public ResponseEntity<List<GoldLayer1>> getPendingFrauds() {

        return ResponseEntity.ok(
                fraudService.getSuspiciousTransactions()
        );
    }

    // ============================================================
    // 🔥 REAL-TIME FRAUD STREAM
    // ============================================================
    @GetMapping("/stream")
    public SseEmitter streamFraudEvents() {

        return fraudSseService.subscribe();
    }

    @PostMapping("/decision")
    public ResponseEntity<String> decideFraud(
            @RequestBody FraudDecisionRequest request) {

        fraudDecisionService.processDecision(request);

        return ResponseEntity.ok("Fraud decision processed successfully");
    }


    @GetMapping("/view/{transactionId}")
    public ResponseEntity<?> viewFraudTransaction(
            @PathVariable Long transactionId) {

        return ResponseEntity.ok(
                fraudService.getFraudView(transactionId)
        );
    }

//    @PostMapping("/fraud/reprocess/simulate")
//    public ResponseEntity<FraudBatchResult> simulateFraud() {
//
//        FraudBatchResult result =
//                paymentValidationService.simulateFraudReprocessing();
//
//        return ResponseEntity.ok(result);
//    }
}