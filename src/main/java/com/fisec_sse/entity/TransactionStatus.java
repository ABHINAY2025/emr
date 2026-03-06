package com.fisec_sse.entity;

public enum TransactionStatus {

    // ======================
    // INITIAL PROCESSING
    // ======================
    IN_PROGRESS("In Progress"),
    VALIDATED("Validated"),
    BIC_PENDING_CORRECTION("Pending BIC Correction"),
    BIC_CORRECTED_PENDING_APPROVAL("Corrected - Pending Approval"),
    CHECKER_APPROVED("Checker Approved"),
    CHECKER_REJECTED("Checker Rejected"),
    CHECKER_PENDING("Checker Pending"),
    REPAIRED(" Repaired"),
    AUTO_CORRECTED(" Auto Corrected"),
    BLOCKED(" blocked"),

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
    SUSPICIOUS("Suspicious"),
    FRAUD_DETECTED("Fraud Detected"),
    FRAUD("Fraud"),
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
}