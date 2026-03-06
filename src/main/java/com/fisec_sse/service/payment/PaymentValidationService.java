package com.fisec_sse.service.payment;

import com.fisec_sse.dto.fraud.FraudDetectionResponse;
import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.entity.TransactionStatus;
import com.fisec_sse.entity.ValidationErrorCode;
import com.fisec_sse.exception.ValidationException;
import com.fisec_sse.service.fraud.FraudDetectionService;
import com.fisec_sse.service.BIC.BicRedisCacheService;
import com.fisec_sse.service.rules.RuleEngineManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentValidationService {

    private final BicRedisCacheService bicRedisCacheService;
    private final FraudDetectionService fraudDetectionService;
    private final RuleEngineManager ruleEngineManager;
    private final TransactionWriterService writerService;

    @Transactional
    public void validateCreditTransfer(GoldLayer1 transfer) {

        long startTime = System.currentTimeMillis();

        System.out.println("\n======================================");
        System.out.println("Processing transaction: " + transfer.getMsgId());

        try {

            System.out.println("STEP 1 → MESSAGE VALIDATION");

            validateMsgId(transfer);

            System.out.println("✔ MsgId validated");


            System.out.println("STEP 2 → BIC VALIDATION");

            boolean bicValid = validateBic(transfer);

            if (!bicValid) {

                System.out.println("BIC validation failed → applying correction rules");

                long correctionStart = System.currentTimeMillis();

                List<String> correctionRules =
                        ruleEngineManager.evaluate(transfer);

                long correctionEnd = System.currentTimeMillis();

                System.out.println(
                        "Correction rule engine executed in "
                                + (correctionEnd - correctionStart)
                                + " ms"
                );

                System.out.println("Correction rules applied → " + correctionRules);

                boolean corrected = validateBic(transfer);

                if (!corrected) {

                    System.out.println("Correction failed → stopping transaction");

                    writerService.write(transfer);

                    logSummary(startTime, transfer);

                    return;
                }

                System.out.println("✔ BIC corrected successfully");
            }

            System.out.println("✔ BIC validation passed");


            transfer.setStatus(TransactionStatus.STP);
            transfer.setErrorReason(ValidationErrorCode.VALID);


            System.out.println("STEP 3 → BUSINESS RULE ENGINE");

            long ruleStart = System.currentTimeMillis();

            List<String> rulesApplied =
                    ruleEngineManager.evaluate(transfer);

            long ruleEnd = System.currentTimeMillis();

            System.out.println(
                    "Rule engine execution time: "
                            + (ruleEnd - ruleStart)
                            + " ms"
            );

            System.out.println("Rules applied → " + rulesApplied);

            System.out.println("Status after rules → " + transfer.getStatus());


            if (transfer.getStatus() == TransactionStatus.STP) {

                System.out.println("STEP 4 → FRAUD DETECTION");

                long fraudStart = System.currentTimeMillis();

                FraudDetectionResponse fraud =
                        fraudDetectionService.detectFraud(transfer);

                long fraudEnd = System.currentTimeMillis();

                System.out.println(
                        "Fraud detection execution time: "
                                + (fraudEnd - fraudStart)
                                + " ms"
                );

                if (fraud != null && fraud.getStatus() != null) {

                    TransactionStatus fraudStatus =
                            TransactionStatus.valueOf(
                                    fraud.getStatus().toUpperCase()
                            );

                    transfer.setStatus(fraudStatus);

                    if (fraudStatus == TransactionStatus.SUSPICIOUS) {

                        transfer.setErrorReason(
                                ValidationErrorCode.FRAUD_DETECTED
                        );
                    }

                    System.out.println("Fraud result → " + fraudStatus);
                }
            }

        } catch (ValidationException ex) {

            System.out.println("Validation error → " + ex.getErrorCode());

            transfer.setStatus(TransactionStatus.STP);
            transfer.setErrorReason(ex.getErrorCode());

        } catch (Exception ex) {

            System.out.println("System error → " + ex.getMessage());

            transfer.setStatus(TransactionStatus.STP);
            transfer.setErrorReason(
                    ValidationErrorCode.UNKNOWN_ERROR
            );
        }

        System.out.println("STEP 5 → DATABASE WRITE");

        writerService.write(transfer);

        logSummary(startTime, transfer);
    }


    private boolean validateBic(GoldLayer1 transfer) {

        String debtorBic = transfer.getDbtrAgtBICFI();
        String creditorBic = transfer.getCdtrAgtBICFI();

        if (debtorBic == null || debtorBic.isBlank()) {

            transfer.setStatus(TransactionStatus.DEBTOR_BIC_NOT_FOUND);
            transfer.setErrorReason(ValidationErrorCode.DEBTOR_BIC_NOT_FOUND);
            return false;
        }

        if (creditorBic == null || creditorBic.isBlank()) {

            transfer.setStatus(TransactionStatus.CREDITOR_BIC_NOT_FOUND);
            transfer.setErrorReason(ValidationErrorCode.CREDITOR_BIC_NOT_FOUND);
            return false;
        }

        debtorBic = normalizeBic(debtorBic);
        creditorBic = normalizeBic(creditorBic);

        transfer.setDbtrAgtBICFI(debtorBic);
        transfer.setCdtrAgtBICFI(creditorBic);

        return bicRedisCacheService.exists(debtorBic)
                && bicRedisCacheService.exists(creditorBic);
    }


    private String normalizeBic(String bic) {

        bic = bic.trim().toUpperCase();

        if (bic.length() == 8) {
            bic = bic + "XXX";
        }

        return bic;
    }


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
    }


    private void logSummary(long startTime, GoldLayer1 transfer) {

        long endTime = System.currentTimeMillis();

        System.out.println("\nFINAL STATUS → " + transfer.getStatus());

        System.out.println(
                "Txn "
                        + transfer.getMsgId()
                        + " completed in "
                        + (endTime - startTime)
                        + " ms"
        );

        System.out.println("======================================\n");
    }
}