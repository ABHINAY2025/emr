package com.fisec_sse.entity;

public enum TransactionStatus {

    // ======================
    // INITIAL PROCESSING
    // ======================
    IN_PROGRESS("In Progress"),
    VALIDATED("Validated"),

    // ======================
    // BIC VALIDATION ERRORS
    // ======================
    BIC_FORMAT_ERROR("BIC Format Error"),
    DEBTOR_BIC_NOT_FOUND("Debtor BIC Not Found"),
    CREDITOR_BIC_NOT_FOUND("Creditor BIC Not Found"),

    // ======================
    // RULE ENGINE STATUSES
    // ======================
    STP("Straight Through Processing"),
    APPROVED("Approved"),
    ON_HOLD("On Hold"),
    REPAIR("To Be Repaired"),
    AUTOCORRECTED("Auto Corrected"),

    // ======================
    // FINAL PROCESSING
    // ======================
    RELEASED("Released"),
    REJECTED("Rejected");

    private final String label;

    TransactionStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}-