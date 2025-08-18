package com.fisec_sse.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QueryResponse {

    private String db_type;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Object result;

    private String interpretation;

    // Keep old one for compatibility
    public static QueryResponse vectorResponse(String interpretation) {
        return new QueryResponse("Vector", null, interpretation);
    }

    // New one that accepts interpretation + full_transactions
    public static QueryResponse vectorResponse(String interpretation, Object fullTransactions) {
        return new QueryResponse("Vector", fullTransactions, interpretation);
    }

    public static QueryResponse dbResponse(String dbType, Object result, String interpretation) {
        return new QueryResponse(dbType, result, interpretation);
    }

    // ✅ Add this method for Generic responses
    public static QueryResponse genericResponse(String content, String interpretation) {
        return new QueryResponse("Generic", content, interpretation);
    }
}
