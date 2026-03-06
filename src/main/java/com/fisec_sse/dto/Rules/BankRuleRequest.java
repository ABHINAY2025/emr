package com.fisec_sse.dto.Rules;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class BankRuleRequest {

    private String networkName;
    private String fileType;
    private boolean replace;

    private String ruleDescription;
    private String ruleName;
    private String ruleSubType;
    private String ruleType;

    // ✅ Changed to LocalDate
    private LocalDate selectedStartDate;
    private LocalDate selectedEndDate;

    private List<ConditionDTO> when;
    private List<ActionDTO> then;
}