package com.fisec_sse.entity;

public enum TransactionStatus {

    IN_PROGRESS("In Progress"),
    VALIDATED("Validated"),
    REJECTED("Rejected");
    

    private final String label;

    TransactionStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

