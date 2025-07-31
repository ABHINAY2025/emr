package com.fisec_sse.controller;

import com.fisec_sse.dto.*;
import com.fisec_sse.repository.PredictionRepository;
import com.fisec_sse.service.BotService;
import com.fisec_sse.service.NotificationService;
import org.springframework.http.MediaType;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fisec_sse.entity.Gold_Layer;
import com.fisec_sse.repository.Gold_Repository;
import com.fisec_sse.service.FinancialForecastService;

import java.io.IOException;
import java.util.ArrayList;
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


    @Autowired
    private BotService botService;

    @Autowired
    private NotificationService notificationService;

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

    @GetMapping(value = "/flow_chart/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamEvents() {
        SseEmitter emitter = new SseEmitter(TIMEOUT);
        AtomicBoolean isCompleted = new AtomicBoolean(false);
        ExecutorService executor = Executors.newSingleThreadExecutor();

        emitters.add(emitter);
        System.out.println("SSE connection started for /flow_chart/sse"); 

        executor.submit(() -> {
            try {
                ObjectMapper objectMapper = new ObjectMapper();

                while (!isCompleted.get()) {
                    // Step 1: Fetch system data from DB/service
                    Map<String, Object> systemData = forecastService.summarizeAllFromDb();

                    // Step 2: Analyze and generate notifications
                    List<Notification> notifications = notificationService.analyze(systemData);

                    // Step 3: Send notifications (always at least one)
                    try {
                        String jsonNotifications = objectMapper.writeValueAsString(notifications);
                        emitter.send(SseEmitter.event()
                                .name("notifications")
                                .data(jsonNotifications));
                    } catch (IOException e) {
                        System.err.println("Error sending notifications: " + e.getMessage());
                    }

                    // Step 4: Send overview data
                    try {
                        String jsonOverview = objectMapper.writeValueAsString(systemData);
                        emitter.send(SseEmitter.event()
                                .name("overview")
                                .data(jsonOverview));
                    } catch (IOException e) {
                        System.err.println("Error sending overview: " + e.getMessage());
                    }

                    // Step 5: Heartbeat
                    try {
                        emitter.send(SseEmitter.event()
                                .name("heartbeat")
                                .data("{\"event\": \"\"}"));
                    } catch (IOException e) {
                        System.err.println("Error sending heartbeat: " + e.getMessage());
                    }

                    Thread.sleep(10000); // Adjust frequency as needed
                }

                emitter.complete();
            } catch (Exception e) {
                System.err.println("SSE error: " + e.getMessage());
                emitter.completeWithError(e);
            } finally {
                executor.shutdown();
                emitters.remove(emitter);
            }
        });

        // Lifecycle callbacks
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


    @PostMapping("/send-query")
    public ResponseEntity<QueryResponse> sendQuery(@RequestBody QueryRequest queryRequest) {
        QueryResponse response = botService.sendQuery(queryRequest); // returns QueryResponse
        return ResponseEntity.ok(response); // Spring will convert it to JSON
    }


}

