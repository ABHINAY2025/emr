package com.fisec_sse.dto.fraud;

import com.fisec_sse.dto.SuspiciousFileDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FraudSummaryDTO {
    private int fraudCount;
    private int suspiciousCount;
    private List<SuspiciousFileDTO> suspiciousFiles;
}
