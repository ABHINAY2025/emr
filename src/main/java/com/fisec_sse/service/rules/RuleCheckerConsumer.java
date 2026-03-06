package com.fisec_sse.service.rules;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fisec_sse.entity.RuleEntity;
import com.fisec_sse.repository.RuleRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class RuleCheckerConsumer {

    @Autowired
    private RuleRepository ruleRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RuleSsePublisher publisher;

    @Autowired
    private RuleService ruleService;   // needed for dashboard metrics

    @KafkaListener(
            topics = "rule-checker-topic",
            containerFactory = "ruleKafkaListenerContainerFactory",
            groupId = "rule-checker-group"
    )
    @Transactional
    public void consumeRule(String message) {

        try {

            RuleEntity rule =
                    objectMapper.readValue(message, RuleEntity.class);

            rule.setApprovalStatus("awaiting");

            ruleRepository.upsertRule(
                    rule.getRuleId(),
                    objectMapper.writeValueAsString(rule.getRuleJson()),
                    rule.getApprovalStatus(),
                    rule.getCreatedAt().atOffset(java.time.ZoneOffset.UTC),
                    rule.getType(),
                    rule.getCustomer()
            );

            System.out.println("✅ Rule consumed successfully: " + rule.getRuleId());

            // ❌ DO NOT publish SSE here

        } catch (Exception e) {
            System.err.println("❌ Rule consumer failed:");
            e.printStackTrace();
        }
    }
}