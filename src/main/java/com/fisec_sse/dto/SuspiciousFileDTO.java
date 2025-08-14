package com.fisec_sse.dto;

import lombok.Data;

@Data
public class SuspiciousFileDTO {

    private String key;
    private String messageId;
    private String creditorName;
    private String debtorName;
    private Double transactionAmount; // matches: tx.getAmount() OR 0.0
    private String network;
    private String fraudStatus;
    private Double riskScore;// matches: tx.getRiskScoreValue() OR int
    private String timestamp;
    private String flaggedReason;

    // ML fields
    private Boolean mlDetected;
    private Integer mlConfidence; // matches: ThreadLocalRandom.nextInt()
    private Boolean autoRuleCreated;
    private String autoRuleId;
    private String ruleDetails;
    private String mlAnalysis;

    // AML fields
    private Integer amlRiskScore; // matches: ThreadLocalRandom.nextInt()
    private String amlScreeningStatus;
    private Boolean sanctionsMatch;
    private String sanctionsList;
    private Boolean pep;
    private Boolean adverseMedia;
    private Boolean structuring;
    private Boolean highRiskCountry;
    private String countryName;
    private String kycStatus;
    private String sourceOfFundsVerified;
    private String transactionPattern;
    private String amlAction;
}
