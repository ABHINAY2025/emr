package com.fisec_sse.controller;

import com.fisec_sse.dto.FraudDetectionResponse;
import com.fisec_sse.dto.SuspiciousFileDTO;
import com.fisec_sse.dto.TopTransactionProjection;
import com.fisec_sse.dto.TypeCountProjection;
import com.fisec_sse.service.FraudDetectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
public class FraudDetectionController {

    private final FraudDetectionService service;

    @Autowired
    private FraudDetectionService fraudDetectionService;

    public FraudDetectionController(FraudDetectionService service) {
        this.service = service;
    }

    @GetMapping
    public FraudDetectionResponse getFraudTransactions(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int offset) {
        return service.getFraudTransactions(pageNo, offset);
    }

    @GetMapping("/top5")
    public Map<String, Object> getTop5Anomalies() {
        return service.getFraudSummary();
    }


    @GetMapping("/fraud/count")
    public ResponseEntity<List<TypeCountProjection>> getDistinctTypeAndStatusCount() {
        List<TypeCountProjection> count = fraudDetectionService.getFraudTypeWithName();
        return ResponseEntity.ok(count);
    }
}
