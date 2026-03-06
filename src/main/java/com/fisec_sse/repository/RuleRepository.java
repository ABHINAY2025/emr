package com.fisec_sse.repository;

import com.fisec_sse.entity.RuleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface RuleRepository extends JpaRepository<RuleEntity, String> {

    // ======================================================
    // UPSERT METHOD
    // ======================================================

    @Modifying
    @Query(value = """
        INSERT INTO rules (rule_id, rule_json, approval_status, created_at, type, customer)
        VALUES (:ruleId, CAST(:ruleJson AS jsonb), :approvalStatus, :createdAt, :type, :customer)
        ON CONFLICT (rule_id)
        DO UPDATE SET
            rule_json = EXCLUDED.rule_json,
            approval_status = EXCLUDED.approval_status,
            type = EXCLUDED.type,
            customer = EXCLUDED.customer
        """,
            nativeQuery = true)
    void upsertRule(
            @Param("ruleId") String ruleId,
            @Param("ruleJson") String ruleJson,
            @Param("approvalStatus") String approvalStatus,
            @Param("createdAt") OffsetDateTime createdAt,
            @Param("type") String type,
            @Param("customer") String customer
    );

    // ======================================================
    // APPROVAL STATUS
    // ======================================================

    List<RuleEntity> findByApprovalStatus(String approvalStatus);

    Optional<RuleEntity> findByRuleId(String ruleId);

    // ======================================================
    // TYPE QUERIES (CASE SAFE)
    // ======================================================

    long countByTypeIgnoreCase(String type);

    long countByApprovalStatus(String approvalStatus);

    long countByTypeAndApprovalStatusIgnoreCase(String type, String approvalStatus);

    // ======================================================
    // DASHBOARD METRICS (ONE QUERY)
    // ======================================================

    @Query(value = """
        SELECT 
            COUNT(*) AS totalRules,
            COUNT(*) FILTER (WHERE approval_status='approved') AS approved,
            COUNT(*) FILTER (WHERE approval_status='awaiting') AS waitingApproval
        FROM rules
        """, nativeQuery = true)
    Map<String,Object> getDashboardMetrics();

}