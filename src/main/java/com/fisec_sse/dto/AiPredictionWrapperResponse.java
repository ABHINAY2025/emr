package com.fisec_sse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AiPredictionWrapperResponse {
    private String idleAmount;
    private List<AiPredictionResponseDto> data;
}
