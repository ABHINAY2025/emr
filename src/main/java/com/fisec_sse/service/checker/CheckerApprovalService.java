package com.fisec_sse.service.checker;

import com.fisec_sse.dto.checker.CheckerApprovalRequest;
import com.fisec_sse.dto.checker.CheckerRepairViewResponse;
import com.fisec_sse.dto.fraud.FraudDetectionResponse;
import com.fisec_sse.dto.views.StatusUpdateEvent;
import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.entity.TransactionAudit;
import com.fisec_sse.entity.TransactionStatus;
import com.fisec_sse.repository.GoldLayer1Repo;
import com.fisec_sse.repository.TransactionAuditRepository;
import com.fisec_sse.service.fraud.FraudDetectionService;
import com.fisec_sse.service.Pacs008Service;
import com.fisec_sse.service.maker.RejectedSseService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CheckerApprovalService {

    private final GoldLayer1Repo goldLayer1Repo;
    private final TransactionAuditRepository auditRepository;
    private final Pacs008Service pacs008Service;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final RejectedSseService rejectedSseService;
    private final FraudDetectionService fraudDetectionService;

    // ============================================================
    // 🔥 CENTRAL SAVE + STATUS EVENT
    // ============================================================
    private void saveAndPublishStatusChange(GoldLayer1 txn,
                                            TransactionStatus oldStatus) {

        GoldLayer1 savedTxn = goldLayer1Repo.save(txn);

        if (oldStatus == null ||
                !savedTxn.getStatus().equals(oldStatus)) {

            kafkaTemplate.send(
                    "transaction.status.updated",
                    new StatusUpdateEvent(
                            savedTxn.getId(),
                            oldStatus,
                            savedTxn.getStatus(),
                            savedTxn.getAmount(),
                            false,
                            Instant.now()
                    )
            );
        }
    }

    // ============================================================
    // 🔥 CHECKER APPROVAL FLOW
    // ============================================================
    public void processApproval(CheckerApprovalRequest request) {

        GoldLayer1 txn = goldLayer1Repo.findById(request.getTransactionId())
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        TransactionAudit audit = auditRepository
                .findTopByTransactionIdAndApprovedFalseOrderByChangedAtDesc(txn.getId())
                .orElseThrow(() -> new RuntimeException("No pending correction found"));

        if (request.isApproved()) {

            // Capture old status BEFORE changes
            TransactionStatus oldStatus = txn.getStatus();

            // 1️⃣ Apply BIC correction
            if ("DEBTOR_BIC".equals(audit.getFieldName())) {
                txn.setDbtrAgtBICFI(audit.getNewValue());
            } else if ("CREDITOR_BIC".equals(audit.getFieldName())) {
                txn.setCdtrAgtBICFI(audit.getNewValue());
            }

            txn.setStatus(TransactionStatus.REPAIRED);

            saveAndPublishStatusChange(txn, oldStatus);

            audit.setApproved(true);
            auditRepository.save(audit);

            // 2️⃣ Fraud re-check
            try {

                FraudDetectionResponse fraudResponse =
                        fraudDetectionService.detectFraud(txn);

                if (fraudResponse != null &&
                        fraudResponse.getStatus() != null) {

                    TransactionStatus fraudStatus =
                            TransactionStatus.valueOf(
                                    fraudResponse.getStatus().toUpperCase()
                            );

                    if (!fraudStatus.equals(txn.getStatus())) {

                        TransactionStatus fraudOldStatus = txn.getStatus();
                        txn.setStatus(fraudStatus);

                        saveAndPublishStatusChange(txn, fraudOldStatus);

                        if (fraudStatus == TransactionStatus.SUSPICIOUS) {

                            rejectedSseService.sendEvent("FRAUD_SUSPICIOUS", txn);
                            kafkaTemplate.send("payment.fraud.suspicious", txn);
                        }
                    }
                }

            } catch (Exception e) {
                System.out.println("Fraud detection failed: " + e.getMessage());
            }

            if (txn.getStatus() == TransactionStatus.REPAIRED) {

                rejectedSseService.sendEvent("CHECKER_APPROVED", txn);
                kafkaTemplate.send("payment.checker.approved", txn);
            }

        } else {

            TransactionStatus oldStatus = txn.getStatus();

            txn.setStatus(TransactionStatus.CHECKER_REJECTED);

            saveAndPublishStatusChange(txn, oldStatus);

            audit.setApproved(false);
            auditRepository.save(audit);

            rejectedSseService.sendEvent("CHECKER_REJECTED", txn);
            kafkaTemplate.send("payment.checker.rejected", txn);
        }
    }

    // ============================================================
    // 🔥 FETCH PENDING FOR CHECKER
    // ============================================================
    public List<Map<String, Object>> getPendingForChecker() {

        List<GoldLayer1> transactions =
                goldLayer1Repo.findByStatusIn(
                        List.of(TransactionStatus.BIC_CORRECTED_PENDING_APPROVAL)
                );

        return transactions.stream().map(txn -> {

            String partyType = null;

            if (txn.getErrorReason() != null) {

                String reason = txn.getErrorReason().name();

                if (reason.startsWith("DEBTOR")) {
                    partyType = "DEBTOR";
                } else if (reason.startsWith("CREDITOR")) {
                    partyType = "CREDITOR";
                }
            }

            Map<String, Object> response = new HashMap<>();
            response.put("transaction", txn);
            response.put("partyType", partyType);

            return response;

        }).toList();
    }

    // ============================================================
    // 🔥 REPAIR VIEW
    // ============================================================
    public CheckerRepairViewResponse getRepairView(Long transactionId) {

        GoldLayer1 txn = goldLayer1Repo.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        TransactionAudit audit = auditRepository
                .findTopByTransactionIdAndApprovedFalseOrderByChangedAtDesc(transactionId)
                .orElseThrow(() -> new RuntimeException("No pending proposal found"));

        String oldXml = pacs008Service.buildIsoXml(txn);

        GoldLayer1 updatedTxn = new GoldLayer1();
        BeanUtils.copyProperties(txn, updatedTxn);

        if ("DEBTOR_BIC".equals(audit.getFieldName())) {
            updatedTxn.setDbtrAgtBICFI(audit.getNewValue());
        } else if ("CREDITOR_BIC".equals(audit.getFieldName())) {
            updatedTxn.setCdtrAgtBICFI(audit.getNewValue());
        }

        String updatedXml = pacs008Service.buildIsoXml(updatedTxn);

        return CheckerRepairViewResponse.builder()
                .transactionId(transactionId)
                .transaction(txn)
                .audit(audit)
                .confidenceScore(audit.getConfidenceScore())
                .oldXml(oldXml)
                .updatedXml(updatedXml)
                .build();
    }
}