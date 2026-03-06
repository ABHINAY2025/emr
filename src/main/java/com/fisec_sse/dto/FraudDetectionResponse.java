package com.fisec_sse.dto;

import com.fisec_sse.dto.fraud.FraudDetectionDto;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class FraudDetectionResponse {
    private int pageNo;
    private int offset;
    private long totalCount;
    private List<FraudDetectionDto> data;
}
