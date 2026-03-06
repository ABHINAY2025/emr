package com.fisec_sse.service.fraud;

import com.fisec_sse.dto.fraud.FraudDecisionRequest;
import com.fisec_sse.dto.views.StatusUpdateEvent;
import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.entity.TransactionStatus;
import com.fisec_sse.entity.ValidationErrorCode;
import com.fisec_sse.repository.GoldLayer1Repo;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class FraudDecisionService {

    private final GoldLayer1Repo goldLayer1Repo;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final FraudSseService fraudSseService;

    public void processDecision(FraudDecisionRequest request) {

        GoldLayer1 txn = goldLayer1Repo.findById(
                request.getTransactionId()
        ).orElseThrow(() ->
                new RuntimeException("Transaction not found")
        );

        if (txn.getStatus() != TransactionStatus.SUSPICIOUS) {
            throw new RuntimeException("Transaction is not suspicious");
        }

        TransactionStatus oldStatus = txn.getStatus();

        if (request.isFraudConfirmed()) {

            // 🔥 Confirmed Fraud
            txn.setStatus(TransactionStatus.FRAUD);
            txn.setErrorReason(ValidationErrorCode.FRAUD_DETECTED);

            saveAndPublishStatusChange(txn, oldStatus);

            kafkaTemplate.send("payment.fraud.confirmed", txn);
            fraudSseService.sendFraudEvent(txn);

        } else {

            // 🔥 Not Fraud → Back to STP
            txn.setStatus(TransactionStatus.STP);
            txn.setErrorReason(ValidationErrorCode.VALID);

            saveAndPublishStatusChange(txn, oldStatus);

            kafkaTemplate.send("payment.fraud.cleared", txn);
            fraudSseService.sendFraudEvent(txn);
        }
    }

    // ============================================================
    // 🔥 CENTRAL STATUS UPDATE EVENT
    // ============================================================

    private void saveAndPublishStatusChange(GoldLayer1 txn,
                                            TransactionStatus oldStatus) {

        GoldLayer1 savedTxn = goldLayer1Repo.save(txn);

        if (!savedTxn.getStatus().equals(oldStatus)) {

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