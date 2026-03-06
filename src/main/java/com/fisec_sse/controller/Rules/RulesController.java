package com.fisec_sse.controller.Rules;

import com.fisec_sse.dto.Rules.BankRuleRequest;
import com.fisec_sse.dto.Rules.CustomerRuleRequest;
import com.fisec_sse.dto.Rules.NetworkRuleRequest;
import com.fisec_sse.entity.RuleEntity;
import com.fisec_sse.service.DCdashboard.DashboardSsePublisher;
import com.fisec_sse.service.rules.RuleService;
import com.fisec_sse.service.rules.RuleSsePublisher;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

@RestController
@RequestMapping("/api/rules")
public class RulesController {

    @Autowired
    private RuleService ruleService;

    @Autowired
    private RuleSsePublisher rulePublisher;

    @Autowired
    private DashboardSsePublisher dashboardPublisher;

    // ======================================================
    // CREATE RULES
    // ======================================================

    @PostMapping("/create/customerRules")
    public ResponseEntity<?> createCustomerRule(@RequestBody CustomerRuleRequest request) {
        return ResponseEntity.ok(ruleService.createCustomerRule(request));
    }

    @PostMapping("/create/bankRules")
    public ResponseEntity<?> createBankRule(@RequestBody BankRuleRequest request) {
        return ResponseEntity.ok(ruleService.createBankRule(request));
    }

    @PostMapping("/create/networkRules")
    public ResponseEntity<?> createNetworkRule(@RequestBody NetworkRuleRequest request) {
        return ResponseEntity.ok(ruleService.createNetworkRule(request));
    }

    // ======================================================
    // FETCH RULES
    // ======================================================

    @GetMapping("/pending")
    public ResponseEntity<List<RuleEntity>> getPendingRules() {
        return ResponseEntity.ok(ruleService.getPendingRules());
    }

    @GetMapping("/approved")
    public ResponseEntity<List<RuleEntity>> getApprovedRules() {
        return ResponseEntity.ok(ruleService.getApprovedRules());
    }

    @GetMapping("/{ruleId}")
    public ResponseEntity<RuleEntity> getRuleById(@PathVariable String ruleId) {
        return ResponseEntity.ok(ruleService.getRuleById(ruleId));
    }

    // ======================================================
    // APPROVE RULE
    // ======================================================

    @PutMapping("/approve/{ruleId}")
    public ResponseEntity<RuleEntity> approveRule(@PathVariable String ruleId) {
        return ResponseEntity.ok(ruleService.approveRule(ruleId));
    }

    // ======================================================
    // RULE STREAM (LIVE RULE EVENTS)
    // ======================================================

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter ruleStream() {

        return rulePublisher.subscribe();

    }

    // ======================================================
    // DASHBOARD STREAM (LIVE METRICS)
    // ======================================================

    @GetMapping(value = "/dashboard/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter dashboardStream() {

        SseEmitter emitter = dashboardPublisher.subscribe();

        try {

            // send initial dashboard state
            emitter.send(
                    SseEmitter.event()
                            .name("dashboard-update")
                            .data(ruleService.getDashboardMetrics())
            );

        } catch (Exception e) {

            emitter.complete();

        }

        return emitter;
    }
}