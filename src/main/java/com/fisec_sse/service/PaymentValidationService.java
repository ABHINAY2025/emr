package com.fisec_sse.service;

import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.entity.TransactionStatus;
import com.fisec_sse.entity.ValidationErrorCode;
import com.fisec_sse.exception.ValidationException;
import org.springframework.kafka.core.KafkaTemplate;
import com.fisec_sse.service.RejectedSseService;
import com.fisec_sse.repository.BicDirectoryRepository;
import com.fisec_sse.repository.GoldLayer1Repo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class PaymentValidationService {

    @Autowired
    private GoldLayer1Repo goldLayer1Repo;

    @Autowired
    private KafkaTemplate<String, GoldLayer1> kafkaTemplate;

    @Autowired
    private BicDirectoryRepository bicDirectoryRepository;

    @Autowired
    private RejectedSseService rejectedSseService; // ✅ ADD THIS


    // ============================================================
// RUN ALL BUSINESS RULES
// ============================================================
    private void runValidations(GoldLayer1 transfer) {

        validateMsgId(transfer);

        String debtorBic = validateBic(
                transfer.getDbtrAgtBICFI(),
                "DEBTOR"
        );

        String creditorBic = validateBic(
                transfer.getCdtrAgtBICFI(),
                "CREDITOR"
        );

        transfer.setDbtrAgtBICFI(debtorBic);
        transfer.setCdtrAgtBICFI(creditorBic);
    }


    public void validateCreditTransfer(GoldLayer1 transfer) {

        try {
            runValidations(transfer);

            transfer.setStatus(TransactionStatus.VALIDATED);
            transfer.setErrorReason(ValidationErrorCode.VALID);

        } catch (ValidationException ex) {

            transfer.setStatus(TransactionStatus.REJECTED);
            transfer.setErrorReason(ex.getErrorCode());

        } catch (Exception ex) {

            transfer.setStatus(TransactionStatus.REJECTED);
            transfer.setErrorReason(ValidationErrorCode.UNKNOWN_ERROR);
        }

        // 🔐 Save once
        goldLayer1Repo.save(transfer);

        // 🚀 If rejected
        if (transfer.getStatus() == TransactionStatus.REJECTED) {

            // Send to Kafka Maker topic
            kafkaTemplate.send("payment.maker.review", transfer);

            // 🔥 Push instantly to frontend via SSE
            rejectedSseService.sendRejected(transfer);
        }

        // Send final result topic
        kafkaTemplate.send("payment.validation.result", transfer);
    }

    // ============================================================
    // MESSAGE ID VALIDATION
    // ============================================================
    private void validateMsgId(GoldLayer1 transfer) {

        String msgId = transfer.getMsgId();

        if (msgId == null || msgId.isBlank()) {
            throw new ValidationException(
                    ValidationErrorCode.MESSAGE_ID_MISSING
            );
        }

        msgId = msgId.trim().toUpperCase();
        transfer.setMsgId(msgId);

        if (!msgId.matches("^MSGID\\d{4}$")) {
            throw new ValidationException(
                    ValidationErrorCode.INVALID_MSG_ID_FORMAT
            );
        }

        // Duplicate check (NEW record only)
        if (goldLayer1Repo.existsByMsgId(msgId)) {
            throw new ValidationException(
                    ValidationErrorCode.DUPLICATE_MSG_ID
            );
        }
    }

    // ============================================================
    // BIC VALIDATION
    // ============================================================
    private String validateBic(String bic, String partyType) {

        if (bic == null || bic.isBlank()) {

            if ("DEBTOR".equals(partyType)) {
                throw new ValidationException(
                        ValidationErrorCode.DEBTOR_BIC_MISSING
                );
            } else {
                throw new ValidationException(
                        ValidationErrorCode.CREDITOR_BIC_MISSING
                );
            }
        }

        bic = bic.trim().toUpperCase();

        if (bic.length() == 8) {
            bic = bic + "XXX";
        }

        if (!bic.matches("^[A-Z]{4}[A-Z]{2}[A-Z0-9]{2}([A-Z0-9]{3})?$")) {

            if ("DEBTOR".equals(partyType)) {
                throw new ValidationException(
                        ValidationErrorCode.DEBTOR_BIC_INVALID_FORMAT
                );
            } else {
                throw new ValidationException(
                        ValidationErrorCode.CREDITOR_BIC_INVALID_FORMAT
                );
            }
        }

        if (!bicDirectoryRepository.existsByBic(bic)) {

            if ("DEBTOR".equals(partyType)) {
                throw new ValidationException(
                        ValidationErrorCode.DEBTOR_BIC_NOT_FOUND
                );
            } else {
                throw new ValidationException(
                        ValidationErrorCode.CREDITOR_BIC_NOT_FOUND
                );
            }
        }

        return bic;
    }
}