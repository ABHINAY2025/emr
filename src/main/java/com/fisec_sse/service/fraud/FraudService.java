package com.fisec_sse.service.fraud;

import com.fisec_sse.dto.fraud.FraudViewResponse;
import com.fisec_sse.dto.views.StatusUpdateEvent;
import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.entity.TransactionStatus;
import com.fisec_sse.repository.GoldLayer1Repo;
import com.fisec_sse.service.Pacs008Service;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FraudService {

    private final GoldLayer1Repo goldLayer1Repo;
    private final Pacs008Service pacs008Service;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    // ============================================================
    // READ ONLY
    // ============================================================

    public List<GoldLayer1> getSuspiciousTransactions() {

        return goldLayer1Repo.findByStatus(
                TransactionStatus.SUSPICIOUS
        );
    }

    public FraudViewResponse getFraudView(Long transactionId) {

        GoldLayer1 txn = goldLayer1Repo.findById(transactionId)
                .orElseThrow(() ->
                        new RuntimeException("Transaction not found")
                );

        String xml = pacs008Service.buildIsoXml(txn);

        return FraudViewResponse.builder()
                .transactionId(transactionId)
                .transaction(txn)
                .xml(xml)
                .build();
    }

    // ============================================================
    // 🔥 FRAUD CONFIRM
    // ============================================================

    public void confirmFraud(Long transactionId) {

        GoldLayer1 txn = goldLayer1Repo.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        TransactionStatus oldStatus = txn.getStatus();

        txn.setStatus(TransactionStatus.FRAUD);

        publishStatusChange(txn, oldStatus);
    }

    // ============================================================
    // 🔥 FRAUD CLEAR (Back to STP)
    // ============================================================

    public void clearFraud(Long transactionId) {

        GoldLayer1 txn = goldLayer1Repo.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        TransactionStatus oldStatus = txn.getStatus();

        txn.setStatus(TransactionStatus.STP);

        publishStatusChange(txn, oldStatus);
    }

    // ============================================================
    // 🔥 CENTRAL STATUS PUBLISH
    // ============================================================

    private void publishStatusChange(GoldLayer1 txn,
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
}