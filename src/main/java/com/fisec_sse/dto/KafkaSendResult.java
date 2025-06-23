package com.fisec_sse.dto;

import com.fisec_sse.entity.GoldLayer1;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class KafkaSendResult {
    private List<GoldLayer1> success;
    private List<GoldLayer1> failed;
}
