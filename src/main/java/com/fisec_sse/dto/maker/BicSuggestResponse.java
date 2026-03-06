package com.fisec_sse.dto.maker;


import lombok.Data;
import java.util.List;

@Data
public class BicSuggestResponse {

    private String input_bic;
    private List<Match> top_k_matches;

    @Data
    public static class Match {
        private String suggested_bic;
        private Double confidence_score;
    }
}
