package com.fisec_sse.service.rules;

import com.fisec_sse.dto.Rules.BankRuleRequest;
import com.fisec_sse.dto.Rules.CustomerRuleRequest;
import com.fisec_sse.dto.Rules.NetworkRuleRequest;
import com.fisec_sse.entity.RuleEntity;
import com.fisec_sse.repository.RuleRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class RuleService {

    @Autowired
    private RuleRepository ruleRepository;

    @Autowired
    private RuleSsePublisher publisher;

    @Autowired
    private RuleKafkaProducer ruleKafkaProducer;

    @PersistenceContext
    private EntityManager entityManager;

    // ======================================================
    // GENERATE RULE ID
    // ======================================================

    private String generateRuleId() {
        Number nextVal = (Number) entityManager
                .createNativeQuery("SELECT nextval('public.rule_seq')")
                .getSingleResult();

        return "r" + nextVal.longValue();
    }

    // ======================================================
    // DASHBOARD METRICS (FIXED)
    // ======================================================

    public Map<String, Long> getDashboardMetrics() {

        Map<String, Object> rawMetrics = ruleRepository.getDashboardMetrics();

        Map<String, Long> metrics = new HashMap<>();

        metrics.put(
                "totalRules",
                ((Number) rawMetrics.get("totalrules")).longValue()
        );

        metrics.put(
                "approved",
                ((Number) rawMetrics.get("approved")).longValue()
        );

        metrics.put(
                "waitingApproval",
                ((Number) rawMetrics.get("waitingapproval")).longValue()
        );

        metrics.put(
                "networkRules",
                ruleRepository.countByTypeIgnoreCase("network")
        );

        metrics.put(
                "bankRules",
                ruleRepository.countByTypeIgnoreCase("bank")
        );

        metrics.put(
                "customerRules",
                ruleRepository.countByTypeIgnoreCase("customer")
        );

        return metrics;
    }



    // ======================================================
// CREATE BANK RULE
// ======================================================

    public RuleEntity createBankRule(BankRuleRequest request) {

        RuleEntity rule = buildBaseRule(
                "bank",
                "wellsforgo",
                request.getRuleName()
        );

        Map<String, Object> json = buildCommonJson();

        json.put("ruleDescription", request.getRuleDescription());
        json.put("fileType", request.getFileType());
        json.put("networkName", request.getNetworkName());
        json.put("ruleType", request.getRuleType());
        json.put("ruleSubType", request.getRuleSubType());
        json.put("replace", request.isReplace());

        putDates(
                json,
                request.getSelectedStartDate(),
                request.getSelectedEndDate()
        );

        json.put("conditions", request.getWhen());
        json.put("actions", request.getThen());

        rule.setRuleJson(json);

        RuleEntity savedRule = ruleRepository.save(rule);

        // send to checker service
        ruleKafkaProducer.sendRuleToChecker(savedRule);



        return savedRule;
    }










    // ======================================================
// CREATE NETWORK RULE
// ======================================================

    public RuleEntity createNetworkRule(NetworkRuleRequest request) {

        RuleEntity rule = buildBaseRule(
                "network",
                "fed/tch",
                request.getNetworkRuleName()
        );

        Map<String, Object> json = buildCommonJson();

        json.put("ruleDescription", request.getNetworkRuleDescription());
        json.put("fileType", request.getFileType());
        json.put("networkName", request.getNetworkName());
        json.put("ruleType", request.getNetworkRuleType());
        json.put("ruleSubType", request.getNetworkRuleSubType());
        json.put("replace", request.isReplace());

        putDates(
                json,
                request.getNetworkSelectedStartDate(),
                request.getNetworkSelectedEndDate()
        );

        json.put("conditions", request.getNetworkWhen());
        json.put("actions", request.getNetworkThen());

        rule.setRuleJson(json);

        RuleEntity savedRule = ruleRepository.save(rule);

        ruleKafkaProducer.sendRuleToChecker(savedRule);



        return savedRule;
    }

    // ======================================================
    // BASE RULE BUILDER
    // ======================================================

    private RuleEntity buildBaseRule(String type, String customer, String ruleName) {

        RuleEntity rule = new RuleEntity();
        rule.setRuleId(generateRuleId());
        rule.setRuleName(ruleName);
        rule.setApprovalStatus("awaiting");
        rule.setCreatedAt(LocalDateTime.now());
        rule.setType(type);
        rule.setCustomer(customer);

        return rule;
    }

    // ======================================================
    // CREATE CUSTOMER RULE
    // ======================================================

    public RuleEntity createCustomerRule(CustomerRuleRequest request) {

        RuleEntity rule = buildBaseRule(
                "customer",
                request.getCustomerName(),
                request.getRuleName()
        );

        Map<String, Object> json = buildCommonJson();

        json.put("ruleDescription", request.getRuleDescription());
        json.put("fileType", request.getFileType());
        json.put("networkName", request.getNetworkName());
        json.put("ruleType", request.getRuleType());
        json.put("ruleSubType", request.getRuleSubType());
        json.put("replace", request.isReplace());

        putDates(json,
                request.getSelectedStartDate(),
                request.getSelectedEndDate());

        json.put("conditions", request.getWhen());
        json.put("actions", request.getThen());

        rule.setRuleJson(json);

        RuleEntity savedRule = ruleRepository.save(rule);

        ruleKafkaProducer.sendRuleToChecker(savedRule);



        return savedRule;
    }

    // ======================================================
    // APPROVE RULE
    // ======================================================

    public RuleEntity approveRule(String ruleId) {

        RuleEntity rule = ruleRepository.findById(ruleId)
                .orElseThrow(() -> new RuntimeException("Rule not found"));

        if (!rule.getApprovalStatus().equals("awaiting")) {
            throw new RuntimeException("Rule already processed");
        }

        rule.setApprovalStatus("approved");

        RuleEntity updated = ruleRepository.save(rule);

        publisher.publishRuleUpdate(updated);



        return updated;
    }

    // ======================================================
    // COMMON JSON
    // ======================================================

    private Map<String, Object> buildCommonJson() {
        Map<String, Object> json = new HashMap<>();
        json.put("version", 1);
        json.put("createdBy", "SYSTEM");
        json.put("priority", 1);
        return json;
    }

    // ======================================================
    // DATE HELPER
    // ======================================================

    private void putDates(Map<String, Object> json,
                          LocalDate start,
                          LocalDate end) {

        json.put("startDate", start != null ? start.toString() : null);
        json.put("endDate", end != null ? end.toString() : null);
    }

    // ======================================================
    // GET RULES
    // ======================================================

    public List<RuleEntity> getPendingRules() {
        return ruleRepository.findByApprovalStatus("awaiting");
    }

    public List<RuleEntity> getApprovedRules() {
        return ruleRepository.findByApprovalStatus("approved");
    }


    // ======================================================
// GET RULE BY ID
// ======================================================

    public RuleEntity getRuleById(String ruleId) {

        return ruleRepository.findById(ruleId)
                .orElseThrow(() -> new RuntimeException("Rule not found"));
    }

}