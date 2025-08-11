package com.fisec_sse.controller;

import com.fisec_sse.dto.FraudDetectionResponse;
import com.fisec_sse.service.FraudDetectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class FraudDetectionController {

    private final FraudDetectionService service;

    @GetMapping
    public FraudDetectionResponse getFraudTransactions(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int offset) {
        return service.getFraudTransactions(pageNo, offset);
    }
}
