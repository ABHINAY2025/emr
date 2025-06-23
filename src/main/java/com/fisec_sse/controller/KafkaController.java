package com.fisec_sse.controller;

import com.fisec_sse.dto.KafkaSendResult;
import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.entity.Gold_Layer;
import com.fisec_sse.service.KafkaProducerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class KafkaController {

    private final KafkaProducerService kafkaProducerService;

    public KafkaController(KafkaProducerService kafkaProducerService) {
        this.kafkaProducerService = kafkaProducerService;
    }

//    @PostMapping("/send-goldLayer")
//    public ResponseEntity<?> sendGoldLayerList(@RequestBody List<GoldLayer1> goldLayerList) {
//        List<GoldLayer1> failed = kafkaProducerService.sendGoldLayerList(goldLayerList);
//
//        if (failed.isEmpty()) {
//            return ResponseEntity.ok("All messages sent to topic 'gold' successfully.");
//        } else {
//            return ResponseEntity.badRequest().body("Some messages failed to send: " + failed);
//        }
//    }

    @PostMapping("/send-goldLayer")
    public ResponseEntity<KafkaSendResult> sendGoldLayerList(@RequestBody List<GoldLayer1> goldLayerList) {
        KafkaSendResult response = kafkaProducerService.sendGoldLayerList(goldLayerList);

        if (response.getFailed().isEmpty()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.MULTI_STATUS).body(response);
        }
    }

}
