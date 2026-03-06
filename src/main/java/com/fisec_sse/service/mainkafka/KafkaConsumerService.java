package com.fisec_sse.service.mainkafka;

import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.service.payment.PaymentValidationService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumerService {

    private final PaymentValidationService validationService;

    @Autowired
    public KafkaConsumerService(PaymentValidationService validationService) {
        this.validationService = validationService;
    }

    // 🔥 Validation Trigger Consumer (JSON → GoldLayer1 auto-converted)
    @Transactional
    @KafkaListener(
            topics = "gold",
            groupId = "validation-group",
            concurrency = "4"
    )
    public void consumeTransaction(GoldLayer1 record) {

        long start = System.currentTimeMillis();

        try {

            // 🔥 Call validation (includes fraud + DB save + Kafka publish)
            validationService.validateCreditTransfer(record);

            long duration = System.currentTimeMillis() - start;

            System.out.printf(
                    "✅ Processed msgId=%s status=%s in %d ms%n",
                    record.getMsgId(),
                    record.getStatus(),
                    duration
            );

        } catch (Exception e) {

            System.err.println("❌ Kafka Processing Failed for msgId="
                    + record.getMsgId());

            e.printStackTrace();

            // Important: rethrow so Kafka error handler works correctly
            throw new RuntimeException("Kafka Processing Failed", e);
        }
    }
}