package com.fisec_sse.controller;

import com.fisec_sse.dto.overviewResponseDto;
import com.fisec_sse.repository.PredictionRepository;
import org.springframework.http.MediaType;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fisec_sse.dto.ApiResponseDto;
import com.fisec_sse.entity.Gold_Layer;
import com.fisec_sse.repository.Gold_Repository;
import com.fisec_sse.service.FinancialForecastService;

import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

@RestController
@RequestMapping("/api")
public class FinancialForecastController {

    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    private static final long TIMEOUT = 3600L * 1000; // 1 hour in milliseconds
    private final AtomicReference<String> latestCustomersData = new AtomicReference<>(); // Ho

    @Autowired
    private FinancialForecastService forecastService;

    @Autowired
    private Gold_Repository goldLayerRepository;

    @GetMapping("/overview")
    public ResponseEntity<List<overviewResponseDto>> getAllPredictionResponses() {
        List<overviewResponseDto> responses = forecastService.overviewResponse();;
        return ResponseEntity.ok(responses);
    }
    @PostMapping("/overviews")
    public String processPayments() {
        System.out.println("Received customers : "  );
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        try {
            List<Gold_Layer> apiResponseDtos = goldLayerRepository.findAll();
            String customersJson = objectMapper.writeValueAsString(apiResponseDtos);
            latestCustomersData.set(customersJson);
            return customersJson;
        } catch (JsonProcessingException e) {
            e.printStackTrace();
            return "Error processing the payments.";
        }
    }

//    @GetMapping("/overview")
//    public String  getSummary() {
//       return "working";
//    }

    @GetMapping(value="/flow_chart/sse",produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamEvents() {
        SseEmitter emitter = new SseEmitter(TIMEOUT);
        AtomicBoolean isCompleted = new AtomicBoolean(false);
        ExecutorService executor = Executors.newSingleThreadExecutor();

        emitters.add(emitter); // Keep track of active emitters

        System.out.println("SSE connection started for /sse");

        executor.submit(() -> {
            try {
                while (!isCompleted.get()) {
                    // Always fetch latest data from DB
                    Map<String, Object> freshData = forecastService.summarizeAllFromDb();
                    String jsonData = new ObjectMapper().writeValueAsString(freshData);

                    emitter.send(SseEmitter.event()
                            .name("overview")
                            .data(jsonData));

                    // Send heartbeat
                    emitter.send(SseEmitter.event()
                            .name("heartbeat")
                            .data("{\"event\": \"\"}"));

                    Thread.sleep(10000); // adjust as needed
                }
                emitter.complete();
            } catch (Exception e) {
                System.err.println("SSE error: " + e.getMessage());
                emitter.completeWithError(e);
            } finally {
                executor.shutdown();
                emitters.remove(emitter); // clean up
            }
        });

        emitter.onCompletion(() -> {
            System.out.println("SSE connection completed.");
            isCompleted.set(true);
        });

        emitter.onTimeout(() -> {
            System.out.println("SSE stream timed out.");
            emitter.complete();
            isCompleted.set(true);
        });

        emitter.onError((throwable) -> {
            System.err.println("SSE error occurred: " + throwable.getMessage());
            isCompleted.set(true);
        });

        return emitter;
    }

}

