package com.fisec_sse.service.payment;

import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.repository.GoldLayer1Repo;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TransactionWriterService {

    private final GoldLayer1Repo repo;

    @Async
    @Transactional
    public void write(GoldLayer1 txn){

        try {

            repo.upsertTransaction(
                    txn.getMsgId(),
                    txn.getCredtm(),
                    txn.getNboftxs(),
                    txn.getSttlmMtd(),
                    txn.getEndToEndId(),
                    txn.getAmount(),
                    txn.getCurrency(),
                    txn.getPaymentSystem(),
                    txn.getCashFlow(),
                    txn.getStatus().name(),
                    txn.getErrorReason().name()
            );

            System.out.println("DB write completed for " + txn.getMsgId());

        } catch (Exception e) {

            System.err.println("DB write failed for " + txn.getMsgId());
            e.printStackTrace();

        }
    }
}