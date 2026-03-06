package com.fisec_sse.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "rules", schema = "public")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RuleEntity {

    @Id
    @Column(name = "rule_id", nullable = false, updatable = false, length = 50)
    private String ruleId;

    // Stored separately for quick search & indexing
    @Column(name = "rule_name", nullable = false, length = 255)
    private String ruleName;

    // Full execution definition
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "rule_json", columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> ruleJson;

    @Column(name = "approval_status", nullable = false, length = 50)
    private String approvalStatus;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // NETWORK / BANK / CUSTOMER
    @Column(name = "type", nullable = false, length = 50)
    private String type;

    // Scope identifier (wellsforgo / fed/tch / actual customer)
    @Column(name = "customer", length = 255)
    private String customer;
}