package com.fisec_sse.service;

import com.fisec_sse.dto.AiPredictionResponseDto;
import com.fisec_sse.dto.AiPredictionWrapperResponse;
import com.fisec_sse.entity.AiPrediction;
import com.fisec_sse.repository.AiPredictionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;


@Service
@RequiredArgsConstructor
public class AiPredictionService {

    private final AiPredictionRepository repository;

    public AiPredictionWrapperResponse getPredictions() {
        // ✅ Fetch records sorted by createdAt (newest first)
//        List<AiPrediction> predictions = repository.findAll()
//                .stream()
//                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
//                .toList();

        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);

        List<AiPrediction> predictions = repository
                .findByCreatedAtBetweenOrderByCreatedAtDesc(startOfDay, endOfDay);


        List<AiPredictionResponseDto> dtoList = new ArrayList<>();
        int counter = 1;

        for (AiPrediction entity : predictions) {
            AiPredictionResponseDto dto = new AiPredictionResponseDto();
            dto.setId("f" + counter++);
            dto.setName(entity.getFundName());

            // Static fallback values if DB does not provide
            //dto.setType("short-term");
            dto.setType(determineType(entity.getFundName()));

            dto.setExpectedReturn(entity.getExpectedReturns());
            dto.setExpectedTrend(entity.getExpectedTrend());
            //dto.setLiquidity("high");
            dto.setLiquidity(determineLiquidity(entity.getFundName()));
            //dto.setMarketTrend("upward");
            dto.setMarketTrend(entity.getMarketTrend());

            dto.setTrendAnalysis(entity.getTrendAnalysis());

            // Numeric values

            dto.setMinInvestment(parseInt(entity.getMinInvestmentAmount()));
            dto.setExpectedReturn(parseDouble(String.valueOf(entity.getExpectedReturns())));

            // Dates
            dto.setInvestedDate(entity.getCreatedAt() != null
                    ? entity.getCreatedAt().toLocalDate().toString()
                    : null);

            // Numeric values
            //dto.setPredictedGrowth(parseDouble(entity.getPredictedGrowth()));

            // Confidence + Risk rating
            double confidence = parseDouble(entity.getMlConfidenceScore());
            dto.setConfidence(confidence);
            dto.setRiskRating(getRiskRating(confidence));

            // AI Recommendation
            dto.setAiRecommendation(entity.getAiRecommendation());

            // Prediction factors (JSON array)
            dto.setPredictedFactors(entity.getPredictionFactors() != null
                    ? entity.getPredictionFactors()
                    : List.of());

            dtoList.add(dto);
        }

        // ✅ IdleAmount = sum of all minInvestments
        int idleAmount = dtoList.stream()
                .mapToInt(AiPredictionResponseDto::getMinInvestment)
                .sum();

        return new AiPredictionWrapperResponse(String.valueOf(idleAmount), dtoList);
    }

    private String getRiskRating(Double confidence) {
        if (confidence <= 20) {
            return "very-low";
        } else if (confidence <= 40) {
            return "low";
        } else if (confidence <= 60) {
            return "medium";
        } else if (confidence <= 80) {
            return "high";
        } else {
            return "very-high";
        }
    }

    private double parseDouble(String value) {
        try {
            return Double.parseDouble(value.replace("%", "")
                    .replaceAll("[^0-9.]", "")
                    .trim());
        } catch (Exception e) {
            return 0.0;
        }
    }

    private int parseInt(String value) {
        try {
            return Integer.parseInt(value.replaceAll("[^0-9]", "").trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private String determineType(String fundName) {
        if (fundName.toLowerCase().contains("sweep")) return "sweep";
        if (fundName.toLowerCase().contains("high-yield")) return "mid-term";
        return "short-term";
    }

    private String determineLiquidity(String fundName) {
        if (fundName.toLowerCase().contains("sweep")) return "instant";
        if (fundName.toLowerCase().contains("high-yield")) return "medium";
        return "high";
    }

//    private String determineMarketTrend(double growth) {
//        return growth > 6 ? "volatile-positive" :
//                growth >= 4 ? "upward" :
//                        growth >= 2 ? "stable" :
//                                "downward";
//    }

}
 