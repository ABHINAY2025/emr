package com.fisec_sse.dto.maker;

import com.fisec_sse.entity.GoldLayer1;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MakerRepairViewResponse {

    private Long transactionId;
    private String suggestedBic;
    private Double confidenceScore;
    private GoldLayer1 transaction;
    private String oldXml;
    private String updatedXml;
}