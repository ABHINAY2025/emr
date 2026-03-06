package com.fisec_sse.dto.maker;

import lombok.Data;

@Data
public class BicCorrectionRequest {

    private Long transactionId;
    private String partyType;     // DEBTOR / CREDITOR
    private String correctedBic;
    private String changedBy;     // maker username
}