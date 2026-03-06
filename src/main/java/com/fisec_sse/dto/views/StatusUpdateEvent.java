package com.fisec_sse.dto.views;

import com.fisec_sse.entity.TransactionStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record StatusUpdateEvent(

        Long transactionId,

        TransactionStatus oldStatus,
        TransactionStatus newStatus,

        BigDecimal amount,

        boolean isNewTransaction,

        Instant eventTime

) {}