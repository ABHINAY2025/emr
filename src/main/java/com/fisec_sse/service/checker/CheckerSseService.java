package com.fisec_sse.service.checker;

import com.fisec_sse.entity.GoldLayer1;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class CheckerSseService {

    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    // ============================================================
    // 🔥 SSE SUBSCRIBE
    // ============================================================
    public SseEmitter subscribe() {

        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);

        emitters.add(emitter);

        // 🔥 Send default connection message immediately
        try {
            emitter.send(
                    SseEmitter.event()
                            .name("CONNECTED")
                            .data("Checker SSE Connected Successfully")
            );
        } catch (IOException e) {
            emitter.complete();
            emitters.remove(emitter);
        }

        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError(e -> emitters.remove(emitter));

        return emitter;
    }

    // ============================================================
    // 🔥 Push real-time checker events (WITH partyType)
    // ============================================================
    public void sendToChecker(GoldLayer1 txn) {

        // 🔥 Determine party type from error reason
        String partyType = null;

        if (txn.getErrorReason() != null) {

            String reason = txn.getErrorReason().name();

            if (reason.startsWith("DEBTOR")) {
                partyType = "DEBTOR";
            } else if (reason.startsWith("CREDITOR")) {
                partyType = "CREDITOR";
            }
        }

        // 🔥 Build enriched response
        Map<String, Object> response = new HashMap<>();
        response.put("transaction", txn);
        response.put("partyType", partyType);

        // 🔥 Send to all active emitters
        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(
                        SseEmitter.event()
                                .name("CHECKER_PENDING")
                                .data(response)
                );
            } catch (IOException e) {
                emitter.complete();
                emitters.remove(emitter);
            }
        }
    }
}