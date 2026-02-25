package com.fisec_sse.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Entity
@Table(name = "rules_manual")
@Data
public class RuleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String ruleLevel;
    private String ruleName;
    private String ruleDescription;

    private String fileType;
    private String networkName;
    private String customerName;

    private String ruleType;
    private String ruleSubType;

    private Integer priority = 1;
    private Boolean replace = false;
    private Boolean approved = false;
    private String status = "ACTIVE";

    private LocalDateTime selectedStartDate;
    private LocalDateTime selectedEndDate;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Object conditions;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Object actions;
}