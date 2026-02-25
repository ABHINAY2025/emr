package com.fisec_sse.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fisec_sse.dto.Rules.BankRuleRequest;
import com.fisec_sse.dto.Rules.CustomerRuleRequest;
import com.fisec_sse.dto.Rules.NetworkRuleRequest;
import com.fisec_sse.entity.RuleEntity;
import com.fisec_sse.repository.RuleRepository;
import com.fisec_sse.service.RuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/create")
public class RulesController {

    @Autowired
    private RuleService ruleService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // ============================================================
    // CUSTOMER LEVEL RULE
    // ============================================================

    @PostMapping("/stpConfigurations")
    public ResponseEntity<?> createCustomerRule(@RequestBody CustomerRuleRequest request) {

        try {
            RuleEntity rule = new RuleEntity();

            rule.setRuleLevel("CUSTOMER");
            rule.setRuleName(request.getRuleName());
            rule.setRuleDescription(request.getRuleDescription());
            rule.setFileType(request.getFileType());
            rule.setCustomerName(request.getCustomerName());
            rule.setNetworkName(request.getNetworkName());
            rule.setRuleType(request.getRuleType());
            rule.setRuleSubType(request.getRuleSubType());
            rule.setReplace(request.isReplace());
            rule.setApproved(false);
            rule.setStatus("ACTIVE");

            rule.setSelectedStartDate(request.getSelectedStartDate());
            rule.setSelectedEndDate(request.getSelectedEndDate());

            rule.setConditions(objectMapper.writeValueAsString(request.getWhen()));

            // Convert "then" action to standard format
            rule.setActions(convertThenToActionJson(request.getThen()));
            

            RuleEntity savedRule = ruleService.saveRule(rule);
            return ResponseEntity.ok(savedRule);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    // ============================================================
    // BANK LEVEL RULE
    // ============================================================

    @PostMapping("/bankRules")
    public ResponseEntity<?> createBankRule(@RequestBody BankRuleRequest request) {

        try {
            RuleEntity rule = new RuleEntity();

            rule.setRuleLevel("BANK");
            rule.setRuleName(request.getRuleName());
            rule.setRuleDescription(request.getRuleDescription());
            rule.setFileType(request.getFileType());
            rule.setNetworkName(request.getNetworkName());
            rule.setRuleType(request.getRuleType());
            rule.setRuleSubType(request.getRuleSubType());
            rule.setReplace(request.isReplace());
            rule.setApproved(false);
            rule.setStatus("ACTIVE");

            rule.setSelectedStartDate(request.getSelectedStartDate());
            rule.setSelectedEndDate(request.getSelectedEndDate());

            rule.setConditions(objectMapper.writeValueAsString(request.getWhen()));
            rule.setActions(convertThenToActionJson(request.getThen()));

            ruleService.saveRule(rule);

            RuleEntity savedRule = ruleService.saveRule(rule);
            return ResponseEntity.ok(savedRule);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    // ============================================================
    // NETWORK LEVEL RULE
    // ============================================================

    @PostMapping("/networkRules")
    public ResponseEntity<?> createNetworkRule(@RequestBody NetworkRuleRequest request) {

        try {
            RuleEntity rule = new RuleEntity();

            rule.setRuleLevel("NETWORK");
            rule.setRuleName(request.getNetworkRuleName());
            rule.setRuleDescription(request.getNetworkRuleDescription());
            rule.setFileType(request.getFileType());
            rule.setNetworkName(request.getNetworkName());
            rule.setRuleType(request.getNetworkRuleType());
            rule.setRuleSubType(request.getNetworkRuleSubType());
            rule.setReplace(request.isReplace());
            rule.setApproved(false);
            rule.setStatus("ACTIVE");

            rule.setSelectedStartDate(request.getNetworkSelectedStartDate());
            rule.setSelectedEndDate(request.getNetworkSelectedEndDate());

            rule.setConditions(objectMapper.writeValueAsString(request.getNetworkWhen()));
            rule.setActions(objectMapper.writeValueAsString(request.getNetworkThen()));

            ruleService.saveRule(rule);

            return ResponseEntity.ok(rule);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    // ============================================================
    // COMMON METHOD TO STANDARDIZE "then"
    // ============================================================

    private String convertThenToActionJson(Object then) throws Exception {

        // Frontend sends: [{ "action": "SUSPICIOUS" }]
        // We convert to: [{ "field": "status", "value": "SUSPICIOUS" }]

        return objectMapper.writeValueAsString(
                objectMapper.readTree(objectMapper.writeValueAsString(then))
                        .deepCopy()
        );
    }
}