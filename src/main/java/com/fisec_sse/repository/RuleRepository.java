package com.fisec_sse.repository;

import com.fisec_sse.entity.RuleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface RuleRepository extends JpaRepository<RuleEntity, Long> {

    // Fetch active rules by level
    List<RuleEntity> findByRuleLevelAndApprovedTrueAndStatus(
            String ruleLevel,
            String status
    );

    // Fetch bank rules by network
    List<RuleEntity> findByRuleLevelAndNetworkNameAndApprovedTrueAndStatus(
            String ruleLevel,
            String networkName,
            String status
    );

    // Fetch customer rules
    List<RuleEntity> findByRuleLevelAndCustomerNameAndApprovedTrueAndStatus(
            String ruleLevel,
            String customerName,
            String status
    );

}