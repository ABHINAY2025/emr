package com.fisec_sse.dto.maker;

import lombok.Data;

@Data
public class BicSuggestRequest {

    private Long transactionId;
    private String partyType; // DEBTOR / CREDITOR
}