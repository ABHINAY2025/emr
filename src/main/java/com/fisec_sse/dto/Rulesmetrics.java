package com.fisec_sse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Rulesmetrics {
    private long totalRules;
    private long awaitingApproval;
    private long approved;
    private long networkRules;
    private long bankRules;
    private long customerRules;
}
