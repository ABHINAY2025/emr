package com.fisec_sse.service;


import com.fisec_sse.entity.RuleEntity;
import com.fisec_sse.repository.RuleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RuleService {

    @Autowired
    private RuleRepository ruleRepository;

    // ============================================================
    // SAVE RULE
    // ============================================================

    public RuleEntity saveRule(RuleEntity rule) {
        return ruleRepository.save(rule);
    }

    // ============================================================
    // FETCH NETWORK RULES
    // ============================================================

    public List<RuleEntity> getActiveNetworkRules() {

        return ruleRepository
                .findByRuleLevelAndApprovedTrueAndStatus(
                        "NETWORK",
                        "ACTIVE"
                );
    }

    // ============================================================
    // FETCH BANK RULES
    // ============================================================

    public List<RuleEntity> getActiveBankRules(String networkName) {

        return ruleRepository
                .findByRuleLevelAndNetworkNameAndApprovedTrueAndStatus(
                        "BANK",
                        networkName,
                        "ACTIVE"
                );
    }

    // ============================================================
    // FETCH CUSTOMER RULES
    // ============================================================

    public List<RuleEntity> getActiveCustomerRules(String customerName) {

        return ruleRepository
                .findByRuleLevelAndCustomerNameAndApprovedTrueAndStatus(
                        "CUSTOMER",
                        customerName,
                        "ACTIVE"
                );
    }
}