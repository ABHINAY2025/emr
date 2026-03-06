


package com.fisec_sse.service.fraud;

import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.repository.GoldLayer1Repo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class FraudKafkaListener {

    @Autowired
    private GoldLayer1Repo goldLayer1Repo;

    @Autowired
    private FraudSseService fraudSseService;

    @KafkaListener(
            topics = "payment.fraud.suspicious",
            groupId = "fraud-group"
    )
    public void consumeFraudSuspicious(GoldLayer1 txn) {

        try {

            System.out.println("🚨 Fraud topic received for msgId: "
                    + txn.getMsgId());

            // Optional: Re-fetch latest state from DB
            GoldLayer1 updated =
                    goldLayer1Repo.findById(txn.getId())
                            .orElse(null);

            if (updated != null) {
                fraudSseService.sendFraudEvent(updated);
            }

        } catch (Exception e) {

            // Do NOT rethrow here (fraud notification should not crash system)
            System.err.println("❌ Fraud listener failed for msgId="
                    + txn.getMsgId());

            e.printStackTrace();
        }
    }
}