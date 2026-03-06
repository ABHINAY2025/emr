package com.fisec_sse.service.rules;

import com.fisec_sse.entity.GoldLayer1;

public class TxnFieldAccessor {

    public static Object get(GoldLayer1 txn, String field) {
        if (txn == null || field == null) return null;

        switch (field) {
            case "amount":
                return txn.getAmount();
            case "paymentSystem":
                return txn.getPaymentSystem();
            case "dbtrName":
                return txn.getDbtrName();
            case "cdtrName":
                return txn.getCdtrName();
            case "dbtrAgtBICFI":
                return txn.getDbtrAgtBICFI();
            case "cdtrAgtBICFI":
                return txn.getCdtrAgtBICFI();
            case "status":
                return txn.getStatus() != null ? txn.getStatus().toString() : null;
            default:
                return null;
        }
    }
}