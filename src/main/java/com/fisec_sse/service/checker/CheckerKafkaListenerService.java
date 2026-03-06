package com.fisec_sse.service.checker;

import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.repository.GoldLayer1Repo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class CheckerKafkaListenerService {

    @Autowired
    private GoldLayer1Repo goldLayer1Repo;

    @Autowired
    private CheckerSseService checkerSseService;

    @KafkaListener(
            topics = "payment.checker.review",
            groupId = "checker-group"
    )
    public void listenCheckerEvents(GoldLayer1 txn) {

        try {

            System.out.println("📋 Checker event received for msgId: "
                    + txn.getMsgId());

            // Optional: fetch latest from DB
            GoldLayer1 updated =
                    goldLayer1Repo.findById(txn.getId())
                            .orElse(null);

            if (updated != null) {
                checkerSseService.sendToChecker(updated);
            }

        } catch (Exception e) {

            System.err.println("❌ Checker listener failed for msgId="
                    + txn.getMsgId());

            e.printStackTrace();
        }
    }
}