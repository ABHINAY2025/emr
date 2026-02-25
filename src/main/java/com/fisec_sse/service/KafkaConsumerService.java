package com.fisec_sse.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fisec_sse.entity.GoldLayer1;

import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumerService {

    private final PaymentValidationService validationService;
    private final ObjectMapper objectMapper;

    @Autowired
    public KafkaConsumerService(PaymentValidationService validationService,
                                ObjectMapper objectMapper) {
        this.validationService = validationService;
        this.objectMapper = objectMapper;
    }

    // 🔥 Validation Trigger Consumer
    @Transactional
    @KafkaListener(topics = "gold", groupId = "validation-group")
    public void consumeTransaction(String message) {

        long start = System.currentTimeMillis();

        try {

            // Deserialize JSON → Entity
            GoldLayer1 record =
                    objectMapper.readValue(message, GoldLayer1.class);

            // Validation handles DB save + Kafka result publishing
            validationService.validateCreditTransfer(record);

            long duration = System.currentTimeMillis() - start;

            System.out.printf(
                    "✅ Processed msgId=%s status=%s in %d ms%n",
                    record.getMsgId(),
                    record.getStatus(),
                    duration
            );

        } catch (Exception e) {

            System.err.println("❌ Kafka Processing Failed");
            e.printStackTrace();

            // 🚀 VERY IMPORTANT → rethrow so Kafka can handle retries properly
            throw new RuntimeException("Kafka Processing Failed", e);
        }
    }
}