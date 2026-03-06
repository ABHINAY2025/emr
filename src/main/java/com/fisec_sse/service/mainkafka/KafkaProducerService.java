package com.fisec_sse.service.mainkafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fisec_sse.dto.KafkaSendResult;
import com.fisec_sse.entity.GoldLayer1;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;


import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
public class KafkaProducerService {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String TOPIC = "gold";

    public KafkaProducerService(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

//    public List<GoldLayer1> sendGoldLayerList(List<GoldLayer1> goldLayerList) {
//        List<GoldLayer1> failedMessages = new ArrayList<>();
//
//        for (GoldLayer1 goldLayer : goldLayerList) {
//            try {
//                String jsonMessage = objectMapper.writeValueAsString(goldLayer);
//                kafkaTemplate.send(TOPIC, jsonMessage);
//                return
//            } catch (Exception e) {
//                failedMessages.add(goldLayer);
//            }
//        }
//    }

//    public KafkaSendResult sendGoldLayerList(List<GoldLayer1> goldLayerList) {
//        List<GoldLayer1> successMessages = new ArrayList<>();
//        List<GoldLayer1> failedMessages = new ArrayList<>();
//
//        for (GoldLayer1 goldLayer : goldLayerList) {
//            try {
//                String jsonMessage = objectMapper.writeValueAsString(goldLayer);
//                kafkaTemplate.send(TOPIC, jsonMessage);
//                successMessages.add(goldLayer);
//            } catch (Exception e) {
//                failedMessages.add(goldLayer);
//            }
//        }
//
//        return new KafkaSendResult(successMessages, failedMessages);
//    }

    // Safe size limit: 950 KB (~1MB Kafka limit is 1048576)
    private static final int MAX_MESSAGE_SIZE_BYTES = 950_000;

    public KafkaSendResult sendGoldLayerList(List<GoldLayer1> goldLayerList) {
        List<GoldLayer1> successMessages = new ArrayList<>();
        List<GoldLayer1> failedMessages = new ArrayList<>();

        sendSafely(goldLayerList, successMessages, failedMessages);

        return new KafkaSendResult(successMessages, failedMessages);
    }

    private void sendSafely(List<GoldLayer1> records, List<GoldLayer1> successMessages, List<GoldLayer1> failedMessages) {
        try {
            String payload = objectMapper.writeValueAsString(records);
            int sizeInBytes = payload.getBytes(StandardCharsets.UTF_8).length;

            if (sizeInBytes > MAX_MESSAGE_SIZE_BYTES && records.size() > 1) {
                int mid = records.size() / 2;
                sendSafely(records.subList(0, mid), successMessages, failedMessages);
                sendSafely(records.subList(mid, records.size()), successMessages, failedMessages);
            } else {
                CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(TOPIC, payload);

                future.thenAccept(result -> {
                    synchronized (successMessages) {
                        successMessages.addAll(records);
                    }
                }).exceptionally(ex -> {
                    synchronized (failedMessages) {
                        failedMessages.addAll(records);
                    }
                    return null;
                });

                future.get(); // wait synchronously for send to complete
            }
        } catch (Exception e) {
            synchronized (failedMessages) {
                failedMessages.addAll(records);
            }
            e.printStackTrace();
        }
    }
}
