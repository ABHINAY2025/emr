package com.fisec_sse.service.rules;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fisec_sse.entity.RuleEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class RuleKafkaProducer {

    private static final String TOPIC = "rule-checker-topic";

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    public void sendRuleToChecker(RuleEntity rule) {
        kafkaTemplate.send(TOPIC, rule);
    }
}