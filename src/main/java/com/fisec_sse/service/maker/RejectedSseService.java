package com.fisec_sse.service.maker;

import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.entity.TransactionStatus;
import com.fisec_sse.repository.GoldLayer1Repo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class RejectedSseService {

    private final List<SseEmitter> emitters =
            new CopyOnWriteArrayList<>();

    @Autowired
    private GoldLayer1Repo goldLayer1Repo;

    // ============================================================
    // 🔥 SSE SUBSCRIBE
    // ============================================================
    public SseEmitter subscribe() {

        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
        emitters.add(emitter);

        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));

        return emitter;
    }

    // ============================================================
    // 🔥 SEND REAL-TIME EVENT
    // ============================================================
    public void sendEvent(String eventName, Object data) {

        Object payload = data;

        // 🔥 If the event data is GoldLayer1, enrich it
        if (data instanceof GoldLayer1 txn) {

            String partyType = null;

            if (txn.getErrorReason() != null) {

                String reason = txn.getErrorReason().name();

                if (reason.startsWith("DEBTOR")) {
                    partyType = "DEBTOR";
                } else if (reason.startsWith("CREDITOR")) {
                    partyType = "CREDITOR";
                }
            }

            Map<String, Object> response = new HashMap<>();
            response.put("transaction", txn);
            response.put("partyType", partyType);

            payload = response;
        }

        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(
                        SseEmitter.event()
                                .name(eventName)
                                .data(payload)
                );
            } catch (IOException e) {
                emitter.complete();
                emitters.remove(emitter);
            }
        }
    }

    // ============================================================
    // 🔥 PAGINATED HISTORICAL FETCH
    // ============================================================
    public Page<Object> getPendingTransactions(int page, int size) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("id").descending()
        );

        Page<GoldLayer1> transactions = goldLayer1Repo.findByStatusIn(
                List.of(
                        TransactionStatus.BIC_PENDING_CORRECTION,
                        TransactionStatus.BIC_FORMAT_ERROR,
                        TransactionStatus.CREDITOR_BIC_NOT_FOUND,
                        TransactionStatus.DEBTOR_BIC_NOT_FOUND,
                        TransactionStatus.ON_HOLD,
                        TransactionStatus.REPAIR,
                        TransactionStatus.CHECKER_REJECTED,
                        TransactionStatus.REJECTED
                ),
                pageable
        );

        return transactions.map(txn -> {

            String partyType = null;

            if (txn.getErrorReason() != null) {

                String reason = txn.getErrorReason().name();

                if (reason.startsWith("DEBTOR")) {
                    partyType = "DEBTOR";
                } else if (reason.startsWith("CREDITOR")) {
                    partyType = "CREDITOR";
                }
            }

            // Build response dynamically
            Map<String, Object> response = new HashMap<>();
            response.put("transaction", txn);
            response.put("partyType", partyType);

            return response;
        });
    }
}