package com.fisec_sse.controller;

import com.fisec_sse.dto.*;
import com.fisec_sse.service.FinancialForecastService;
import com.fisec_sse.service.KafkaConsumerService;
import com.fisec_sse.service.NotificationService;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

@RestController
@RequestMapping("/api")
public class FinancialForecastController {

    private final List<SseEmitter> emitters =
            Collections.synchronizedList(new ArrayList<>());

    private final ScheduledExecutorService scheduler =
            Executors.newScheduledThreadPool(10);

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private FinancialForecastService forecastService;

    @Autowired
    private KafkaConsumerService kafkaConsumerService;

    @Autowired
    private NotificationService notificationService;

    // -------------------------------------------------
    // 🔹 OVERVIEW
    // -------------------------------------------------

    @GetMapping("/overview")
    public ResponseEntity<List<overviewResponseDto>> getOverview() {
        return ResponseEntity.ok(forecastService.overviewResponse());
    }

    // -------------------------------------------------
    // 🔹 MANUAL REVALIDATION
    // -------------------------------------------------

//    @PostMapping("/revalidate")
//    public ResponseEntity<String> revalidate() {
//        kafkaConsumerService.revalidateExistingRecords();
//        return ResponseEntity.ok("Revalidation triggered successfully");
//    }
//
//     -------------------------------------------------
//     🔹 SSE STREAM
//     -------------------------------------------------

    @GetMapping(value = "/flow_chart/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamEvents() {

        // 🔥 STEP 1: Trigger validation before streaming
//        kafkaConsumerService.revalidateExistingRecords();

        SseEmitter emitter = new SseEmitter(5 * 60 * 1000L);
        AtomicBoolean isCompleted = new AtomicBoolean(false);

        emitters.add(emitter);

        AtomicReference<ScheduledFuture<?>> taskRef = new AtomicReference<>();

        ScheduledFuture<?> task = scheduler.scheduleAtFixedRate(() -> {

            if (isCompleted.get()) return;

            try {

                Map<String, Object> systemData =
                        forecastService.summarizeOnlyValidated(); // ✅ only validated

                List<Notification> notifications =
                        notificationService.analyze(systemData);

                emitter.send(
                        SseEmitter.event()
                                .name("notifications")
                                .data(objectMapper.writeValueAsString(notifications))
                );

                emitter.send(
                        SseEmitter.event()
                                .name("overview")
                                .data(objectMapper.writeValueAsString(systemData))
                );

                emitter.send(
                        SseEmitter.event()
                                .name("heartbeat")
                                .data("{}")
                );

            } catch (Exception ex) {
                cleanupEmitter(emitter, taskRef.get(), isCompleted);
            }

        }, 0, 5, TimeUnit.SECONDS); // 🔥 reduced delay

        taskRef.set(task);

        emitter.onCompletion(() ->
                cleanupEmitter(emitter, taskRef.get(), isCompleted));

        emitter.onTimeout(() ->
                cleanupEmitter(emitter, taskRef.get(), isCompleted));

        emitter.onError((ex) ->
                cleanupEmitter(emitter, taskRef.get(), isCompleted));

        return emitter;
    }


    // -------------------------------------------------
    // 🔹 CLEANUP METHOD
    // -------------------------------------------------

    private void cleanupEmitter(SseEmitter emitter,
                                ScheduledFuture<?> task,
                                AtomicBoolean flag) {

        if (!flag.getAndSet(true)) {
            task.cancel(true);
            emitter.complete();
            emitters.remove(emitter);
        }
    }
}
