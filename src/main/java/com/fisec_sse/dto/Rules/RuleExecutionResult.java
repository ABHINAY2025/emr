package com.fisec_sse.dto.Rules;

import com.fisec_sse.entity.GoldLayer1;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class RuleExecutionResult {

    private GoldLayer1 transaction;

    private List<String> appliedRuleIds = new ArrayList<>();

    private List<String> appliedRuleNames = new ArrayList<>();

    private int totalRulesEvaluated;

    private int totalRulesApplied;

    private LocalDateTime executionTime;
}