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
import java.util.Collections;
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
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

@RestController
@RequestMapping("/api")
public class FinancialForecastController {

    private final List<SseEmitter> emitters = Collections.synchronizedList(new ArrayList<>());
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(10);
    private final ObjectMapper objectMapper = new ObjectMapper();


    @Autowired
    private FinancialForecastService forecastService;

    @Autowired
    private Gold_Repository goldLayerRepository;



    @Autowired
    private NotificationService notificationService;

    @GetMapping("/overview")
    public ResponseEntity<List<overviewResponseDto>> getAllPredictionResponses() {
        List<overviewResponseDto> responses = forecastService.overviewResponse();;
        return ResponseEntity.ok(responses);
    }


    @GetMapping(value = "/flow_chart/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamEvents() {
        SseEmitter emitter = new SseEmitter(5 * 60 * 1000L); // 5 minutes timeout
        AtomicBoolean isCompleted = new AtomicBoolean(false);

        emitters.add(emitter);
//        System.out.println("SSE connection started for /flow_chart/sse");

        ScheduledFuture<?> task = scheduler.scheduleAtFixedRate(() -> {
            if (isCompleted.get()) return;

            try {
                Map<String, Object> systemData = forecastService.summarizeAllFromDb();
                List<Notification> notifications = notificationService.analyze(systemData);

                // Send notifications
                try {
                    String jsonNotifications = objectMapper.writeValueAsString(notifications);
                    emitter.send(SseEmitter.event().name("notifications").data(jsonNotifications));
                } catch (Exception ex) {
                    logAndExit(ex, emitter, isCompleted, "notifications");
                    return;
                }

                // Send system overview
                try {
                    String jsonOverview = objectMapper.writeValueAsString(systemData);
                    emitter.send(SseEmitter.event().name("overview").data(jsonOverview));
                } catch (Exception ex) {
                    logAndExit(ex, emitter, isCompleted, "overview");
                    return;
                }

                // Heartbeat
                try {
                    emitter.send(SseEmitter.event().name("heartbeat").data("{}"));
                } catch (Exception ex) {
                    logAndExit(ex, emitter, isCompleted, "heartbeat");
                }

            } catch (Exception e) {
                System.err.println("Unexpected SSE error: " + e.getMessage());
                logAndExit(e, emitter, isCompleted, "loop");
            }
        }, 0, 10, TimeUnit.SECONDS); // Run every 10 seconds

        // Cleanup handlers
        Runnable cleanup = () -> {
            if (!isCompleted.getAndSet(true)) {
                task.cancel(true);
                emitter.complete();
                emitters.remove(emitter);
//                System.out.println("Emitter cleaned up");
            }
        };

        emitter.onCompletion(() -> {
//            System.out.println("SSE completed by client.");
            cleanup.run();
        });

        emitter.onTimeout(() -> {
//            System.out.println("SSE timed out.");
            cleanup.run();
        });

        emitter.onError((throwable) -> {
            // System.err.println("SSE error: " + throwable.getMessage());
            cleanup.run();
        });

        return emitter;
    }


private void logAndExit(Exception ex, SseEmitter emitter, AtomicBoolean isCompleted, String source) {
    // System.err.println("Error in SSE (" + source + "): " + ex.getMessage());
    isCompleted.set(true);
    try {
        emitter.complete(); // Don't call completeWithError, avoid HTTP error mapping
    } catch (Exception ignore) {}
    emitters.remove(emitter);
}





}

