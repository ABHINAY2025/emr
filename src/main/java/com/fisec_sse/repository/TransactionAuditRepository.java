package com.fisec_sse.repository;

import com.fisec_sse.entity.TransactionAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TransactionAuditRepository
        extends JpaRepository<TransactionAudit, Long> {

    Optional<TransactionAudit>
    findTopByTransactionIdAndApprovedFalseOrderByChangedAtDesc(Long transactionId);
}