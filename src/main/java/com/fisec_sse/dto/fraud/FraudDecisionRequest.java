package com.fisec_sse.dto.fraud;

import lombok.Data;

@Data
public class FraudDecisionRequest {

    private Long transactionId;
    private boolean fraudConfirmed;  // true = fraud, false = clean
    private String decidedBy;        // optional (auditing)
}