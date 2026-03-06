package com.fisec_sse.dto.Rules;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class CustomerRuleRequest {

    private String customerName;
    private String fileType;
    private String networkName;
    private boolean replace;

    private String ruleDescription;
    private String ruleName;
    private String ruleSubType;
    private String ruleType;

    private LocalDate selectedStartDate;
    private LocalDate selectedEndDate;

    private List<ConditionDTO> when;
    private List<ActionDTO> then;
}