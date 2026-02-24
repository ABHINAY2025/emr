package com.fisec_sse.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.repository.GoldLayer1Repo;

import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumerService {

    private final ObjectMapper objectMapper;

    @Autowired
    private PaymentValidationService validationService;

    @Autowired
    private GoldLayer1Repo goldLayer1Repo;

    public KafkaConsumerService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    // ===================================================
    // 🔥 KAFKA CONSUMER (Validation Trigger Only)
    // ===================================================

    @Transactional
    @KafkaListener(topics = "gold", groupId = "my-consumer-group")
    public void consumeTransaction(String message) {

        long start = System.currentTimeMillis();

        try {

            // ✅ Deserialize SINGLE object (not list)
            GoldLayer1 record =
                    objectMapper.readValue(message, GoldLayer1.class);

            // 🔥 Kafka triggers validation
            validationService.validateCreditTransfer(record);

            // 🚀 Save single validated/rejected record
            goldLayer1Repo.save(record);

            long duration = System.currentTimeMillis() - start;

            System.out.printf(
                    "✅ Processed msgId=%s in %d ms%n",
                    record.getMsgId(),
                    duration
            );

        } catch (Exception e) {
            System.err.println("❌ Kafka Processing Failed");
            e.printStackTrace();
            throw new RuntimeException("Kafka Processing Failed", e);
        }
    }
}