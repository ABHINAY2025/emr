package com.fisec_sse.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface TopTransactionProjection {
    String getCustomerName();
    String getCreditorName();
    String getNetwork();
    BigDecimal getAmount();
    String getMessageId();
    Double getRiskScoreValue();
    String getTypeAndStatus();
    LocalDateTime getDate();
}
