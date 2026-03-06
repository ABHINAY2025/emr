package com.fisec_sse.service.maker;

import com.fisec_sse.dto.maker.BicCorrectionRequest;
import com.fisec_sse.dto.maker.BicSuggestResponse;
import com.fisec_sse.dto.maker.MakerRepairViewResponse;
import com.fisec_sse.dto.views.StatusUpdateEvent;
import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.entity.TransactionAudit;
import com.fisec_sse.entity.TransactionStatus;
import com.fisec_sse.repository.GoldLayer1Repo;
import com.fisec_sse.repository.TransactionAuditRepository;
import com.fisec_sse.service.BIC.BicSuggestionService;
import com.fisec_sse.service.Pacs008Service;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class MakerCorrectionService {

    private final GoldLayer1Repo goldLayer1Repo;
    private final TransactionAuditRepository auditRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final RejectedSseService rejectedSseService;
    private final BicSuggestionService bicSuggestionService;
    private final Pacs008Service pacs008Service;

    // ============================================================
    // 🔥 CENTRAL STATUS SAVE + DASHBOARD EVENT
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
    // 🔥 SUGGEST BIC
    // ============================================================
    public BicSuggestResponse suggestBic(Long transactionId, String partyType) {

        GoldLayer1 txn = goldLayer1Repo.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        String bic;
        String address;

        if ("DEBTOR".equalsIgnoreCase(partyType)) {
            bic = txn.getDbtrAgtBICFI();
            address = txn.getDbtrStreetName();
        } else {
            bic = txn.getCdtrAgtBICFI();
            address = txn.getCdtrStreetName();
        }

        String reason = txn.getErrorReason() != null
                ? txn.getErrorReason().name()
                : "BIC_SUGGESTION_REQUEST";

        return bicSuggestionService.getSuggestion(bic, reason, address);
    }

    // ============================================================
    // 🔥 REPAIR VIEW
    // ============================================================
    public MakerRepairViewResponse getRepairView(Long transactionId,
                                                 String partyType) {

        GoldLayer1 txn = goldLayer1Repo.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        String oldXml = pacs008Service.buildIsoXml(txn);

        BicSuggestResponse suggestion =
                suggestBic(transactionId, partyType);

        String suggestedBic = null;
        Double confidenceScore = null;

        if (suggestion.getTop_k_matches() != null &&
                !suggestion.getTop_k_matches().isEmpty()) {

            BicSuggestResponse.Match bestMatch =
                    suggestion.getTop_k_matches().get(0);

            suggestedBic = bestMatch.getSuggested_bic();
            confidenceScore = bestMatch.getConfidence_score();
        }

        GoldLayer1 updatedTxn = new GoldLayer1();
        BeanUtils.copyProperties(txn, updatedTxn);

        if ("DEBTOR".equalsIgnoreCase(partyType)) {
            updatedTxn.setDbtrAgtBICFI(suggestedBic);
        } else {
            updatedTxn.setCdtrAgtBICFI(suggestedBic);
        }

        String updatedXml = pacs008Service.buildIsoXml(updatedTxn);

        return MakerRepairViewResponse.builder()
                .transactionId(transactionId)
                .transaction(txn)
                .suggestedBic(suggestedBic)
                .confidenceScore(confidenceScore)
                .oldXml(oldXml)
                .updatedXml(updatedXml)
                .build();
    }

    // ============================================================
    // 🔥 CORRECT BIC (Maker Confirms)
    // ============================================================
    public void correctBic(BicCorrectionRequest request) {

        GoldLayer1 txn = goldLayer1Repo.findById(request.getTransactionId())
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        TransactionStatus oldStatus = txn.getStatus();

        String oldValue;

        if ("DEBTOR".equalsIgnoreCase(request.getPartyType())) {
            oldValue = txn.getDbtrAgtBICFI();
        } else {
            oldValue = txn.getCdtrAgtBICFI();
        }

        BicSuggestResponse suggestion =
                suggestBic(request.getTransactionId(), request.getPartyType());

        Double confidenceScore = null;

        if (suggestion.getTop_k_matches() != null &&
                !suggestion.getTop_k_matches().isEmpty()) {

            confidenceScore = suggestion.getTop_k_matches()
                    .get(0)
                    .getConfidence_score();
        }

        // Save audit record
        TransactionAudit audit = new TransactionAudit();
        audit.setTransactionId(txn.getId());
        audit.setFieldName(request.getPartyType() + "_BIC");
        audit.setOldValue(oldValue);
        audit.setNewValue(request.getCorrectedBic());
        audit.setChangedBy(request.getChangedBy());
        audit.setChangedAt(LocalDateTime.now());
        audit.setApproved(false);
        audit.setConfidenceScore(confidenceScore);

        auditRepository.save(audit);

        // Update status to pending approval
        txn.setStatus(TransactionStatus.BIC_CORRECTED_PENDING_APPROVAL);

        saveAndPublishStatusChange(txn, oldStatus);

        // Notify checker
        rejectedSseService.sendEvent("CHECKER_PENDING", txn);
        kafkaTemplate.send("payment.checker.review", txn);
    }
}