package com.fisec_sse.dto.fraud;

import com.fisec_sse.entity.GoldLayer1;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FraudViewResponse {

    private Long transactionId;
    private GoldLayer1 transaction;
    private String xml;
}