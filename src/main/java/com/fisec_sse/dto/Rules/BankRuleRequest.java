package com.fisec_sse.dto.Rules;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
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

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime selectedStartDate;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime selectedEndDate;

    private List<ConditionDTO> when;
    private List<ActionDTO> then;
}
