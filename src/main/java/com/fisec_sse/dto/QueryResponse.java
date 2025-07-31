package com.fisec_sse.dto;

public class QueryResponse {
    private String interpretation;

    public QueryResponse(String query, String s) {
    }

    public QueryResponse() {

    }

    // Getter and Setter
    public String getInterpretation() {
        return interpretation;
    }

    public void setInterpretation(String interpretation) {
        this.interpretation = interpretation;
    }
}
