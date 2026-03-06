package com.fisec_sse.service.rules;

import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.repository.GoldLayer1Repo;
import com.fisec_sse.service.payment.PaymentValidationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionReprocessingService {

    private final GoldLayer1Repo goldRepo;
    private final PaymentValidationService paymentValidationService;

    @Transactional
    public void reprocessTop100Transactions() {

        List<GoldLayer1> transactions =
                goldRepo.findTop100ByOrderByIdDesc();

        int processed = 0;
        int updated = 0;
        int failed = 0;

        for (GoldLayer1 txn : transactions) {

            try {

                if (txn == null) {
                    continue;
                }

                processed++;

                System.out.println(
                        "Reprocessing txn: " + txn.getMsgId()
                );

                // ------------------------------------------------
                // FULL PIPELINE EXECUTION
                // Validation → Rule Engine → Fraud → Save → Event
                // ------------------------------------------------
                paymentValidationService.validateCreditTransfer(txn);

                updated++;

            } catch (Exception e) {

                failed++;

                System.err.println(
                        "Error processing txn: "
                                + txn.getMsgId()
                                + " | "
                                + e.getMessage()
                );

                e.printStackTrace();
            }
        }

        // ------------------------------------------------
        // Summary Log
        // ------------------------------------------------
        System.out.println("================================");
        System.out.println("Reprocessing Summary");
        System.out.println("Total processed : " + processed);
        System.out.println("Successful      : " + updated);
        System.out.println("Failed          : " + failed);
        System.out.println("================================");
    }
}