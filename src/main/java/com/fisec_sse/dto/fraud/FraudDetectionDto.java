package com.fisec_sse.dto.fraud;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FraudDetectionDto {
    private String msg_id;
    private String creation_date_time;
    private BigDecimal amount;
    private String debtor_name;
    private String debtor_address;
    private String debtor_account_id;
    private String creditor_name;
    private String creditor_address;
    private String creditor_account_id;
    private String debtor_network_type;
    private String creditor_network_type;
    private String debtor_bank_name;
    private String creditor_bank_name;
    private String transaction_date;
    private String fraud_status;

}
