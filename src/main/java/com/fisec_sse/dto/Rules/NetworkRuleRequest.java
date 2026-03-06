package com.fisec_sse.dto.Rules;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class NetworkRuleRequest {

    private String networkRuleName;
    private String fileType;
    private String networkName;
    private boolean replace;

    private String networkRuleDescription;
    private String networkRuleSubType;
    private String networkRuleType;

    // ✅ Changed to LocalDate
    private LocalDate networkSelectedStartDate;
    private LocalDate networkSelectedEndDate;

    private List<ConditionDTO> networkWhen;
    private List<ActionDTO> networkThen;
}