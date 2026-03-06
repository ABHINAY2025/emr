package com.fisec_sse.dto.checker;

import lombok.Data;

@Data
public class CheckerApprovalRequest {

    private Long transactionId;
    private boolean approved;
    private String checkerName;
}