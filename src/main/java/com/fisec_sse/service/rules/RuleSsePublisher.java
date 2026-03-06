package com.fisec_sse.service.rules;

import com.fisec_sse.entity.RuleEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class RuleSsePublisher {

    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    // ======================================================
    // CLIENT SUBSCRIBE (RULE STREAM)
    // ======================================================

    public SseEmitter subscribe() {

        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
        emitters.add(emitter);

        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError((e) -> emitters.remove(emitter));

        // connection confirmation
        try {
            emitter.send(
                    SseEmitter.event()
                            .name("connected")
                            .data("Rule stream connected")
            );
        } catch (IOException ignored) {}

        return emitter;
    }

    // ======================================================
    // RULE UPDATE EVENT
    // ======================================================

    public void publishRuleUpdate(RuleEntity rule) {

        for (SseEmitter emitter : emitters) {

            try {

                emitter.send(
                        SseEmitter.event()
                                .name("rule-update")
                                .data(rule)
                );

            } catch (Exception e) {

                emitter.complete();
                emitters.remove(emitter);

            }
        }
    }

    // ======================================================
    // HEARTBEAT (keeps SSE alive)
    // ======================================================

    public void heartbeat() {

        for (SseEmitter emitter : emitters) {

            try {

                emitter.send(
                        SseEmitter.event()
                                .name("ping")
                                .data("alive")
                );

            } catch (Exception e) {

                emitter.complete();
                emitters.remove(emitter);

            }
        }
    }
}