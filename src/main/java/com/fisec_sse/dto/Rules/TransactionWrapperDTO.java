package com.fisec_sse.dto.Rules;

import com.fisec_sse.entity.GoldLayer1;
import lombok.Data;

@Data
public class TransactionWrapperDTO {

    private String schema;
    private GoldLayer1 firstRow;
    private String table;
}