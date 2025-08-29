package com.fisec_sse.controller;

import com.fisec_sse.dto.AiPredictionWrapperResponse;
import com.fisec_sse.service.AiPredictionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai-predictions")
@RequiredArgsConstructor
public class AiPredictionController {

    private final AiPredictionService service;

    @GetMapping
    public ResponseEntity<AiPredictionWrapperResponse> getAllPredictions() {
        return ResponseEntity.ok(service.getPredictions());
    }
}

