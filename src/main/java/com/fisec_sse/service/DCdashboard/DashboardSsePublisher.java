package com.fisec_sse.service.DCdashboard;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class DashboardSsePublisher {

    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    // ======================================================
    // CLIENT SUBSCRIBE (DASHBOARD STREAM)
    // ======================================================

    public SseEmitter subscribe() {

        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
        emitters.add(emitter);

        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError((e) -> emitters.remove(emitter));

        return emitter;
    }

    // ======================================================
    // DASHBOARD UPDATE EVENT
    // ======================================================

    public void publishMetrics(Map<String, Long> metrics) {

        for (SseEmitter emitter : emitters) {

            try {

                emitter.send(
                        SseEmitter.event()
                                .name("dashboard-update")
                                .data(metrics)
                );

            } catch (Exception e) {

                emitter.complete();
                emitters.remove(emitter);

            }
        }
    }
}