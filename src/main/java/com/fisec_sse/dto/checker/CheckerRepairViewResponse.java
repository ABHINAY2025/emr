package com.fisec_sse.dto.checker;

import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.entity.TransactionAudit;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CheckerRepairViewResponse {

    private Long transactionId;
    private GoldLayer1 transaction;
    private TransactionAudit audit;
    private Double confidenceScore;

    private String oldXml;
    private String updatedXml;
}