package com.fisec_sse.dto.fraud;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FraudBatchResult {

    private int totalTransactions;
    private int suspiciousCount;
    private int stpCount;
    private int errorCount;

}