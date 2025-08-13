package com.fisec_sse.dto;

import java.time.LocalDateTime;

public interface TopTransactionProjection {
    String getMessageId();
    String getCustomerName();
    Double getAmount();
    Double getRiskScoreValue();
    String getTypeAndStatus();
    LocalDateTime getDate();
}
