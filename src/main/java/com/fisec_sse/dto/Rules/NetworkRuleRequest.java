package com.fisec_sse.dto.Rules;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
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

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime networkSelectedStartDate;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime networkSelectedEndDate;

    private List<ConditionDTO> networkWhen;
    private List<ActionDTO> networkThen;
}