package com.fisec_sse.service;

import com.fisec_sse.dto.*;
import com.fisec_sse.projection.FraudDetectionProjection;
import com.fisec_sse.repository.FraudDetectionRepository;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor// generates constructor for final fields
public class FraudDetectionService {

    private  FraudDetectionRepository repository;

    @Autowired
    private FraudDetectionRepository fraudDetectionRepository;

    public FraudDetectionResponse getFraudTransactions(int pageNo, int offset) {
        List<FraudDetectionProjection> results = repository.findFraudTransactions(pageNo, offset);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        List<FraudDetectionDto> data = results.stream().map(r -> new FraudDetectionDto(
                r.getMsgId(),
                r.getCredtm() != null ? r.getCredtm() : null,
                r.getAmount(),
                r.getDbtrName(),
                r.getDbtrStreetName(),
                r.getDbtrAcctId(),
                r.getCdtrName(),
                r.getCdtrStreetName(),
                r.getCdtrAcctId(),
                r.getDbtrAgtClrSysIdCode(),
                r.getCdtrAgtClrSysIdCode(),
                r.getDbtrAgtName(),
                r.getCdtrAgtName(),
                r.getCredtm() != null ? r.getCredtm() : null,
                r.getFraudType()
        )).collect(Collectors.toList());

        long totalCount = repository.countFraudTransactions();

        return new FraudDetectionResponse(pageNo, offset, totalCount, data);
    }

    public Map<String, Object> getFraudSummary() {
        // 1️⃣ Fraud counts
        List<TypeCountProjection> fraudCounts = repository.countFraudTypeWithName();

        int fraudCount = 0;
        int suspiciousCount = 0;

        for (TypeCountProjection count : fraudCounts) {
            if ("unusual_amount".equalsIgnoreCase(count.getTypeName())) {
//                System.out.print(count.getTypeName());
                fraudCount = Math.toIntExact(count.getCount());
            } else if ("fraud_purpose".equalsIgnoreCase(count.getTypeName())) {
                suspiciousCount = Math.toIntExact(count.getCount());
            }
        }

        // 2️⃣ Top 5 transactions (partial data)
        List<TopTransactionProjection> topTransactions = repository.findTop5FraudTransactions();

        List<SuspiciousFileDTO> suspiciousFiles = topTransactions.stream()
                .map(tx -> {
                    SuspiciousFileDTO dto = new SuspiciousFileDTO(); // defaults already blank

                    // Only set fields we actually have from the query
                    dto.setDebtorName(
                            tx.getCustomerName() != null ? tx.getCustomerName() : "Unknown Customer"
                    );
                    dto.setTransactionAmount(
                            tx.getAmount() != null ? tx.getAmount().doubleValue() : 0.0
                    );
                    dto.setMessageId(
                            tx.getMessageId() != null ? tx.getMessageId() : "MSG-" + UUID.randomUUID()
                    );
                    double riskScore = tx.getRiskScoreValue() != null
                            ? tx.getRiskScoreValue()
                            : (double) ThreadLocalRandom.current().nextInt(60, 100);

                    dto.setRiskScore(
                            BigDecimal.valueOf(riskScore)
                                    .setScale(2, RoundingMode.DOWN) // Truncate to 2 decimal places
                                    .doubleValue()
                    );
                    dto.setFraudStatus(
                            tx.getTypeAndStatus() != null ? tx.getTypeAndStatus() : "Suspicious"
                    );
                    dto.setFlaggedReason(
                            tx.getTypeAndStatus() != null ? tx.getTypeAndStatus() : "Automated risk detection"
                    );
                    dto.setTimestamp(
                            tx.getDate() != null ? tx.getDate().toString() : LocalDateTime.now().toString()
                    );

                    // Generate a "key" — use messageId if no ID available
                    dto.setKey(tx.getMessageId() != null ? tx.getMessageId() : UUID.randomUUID().toString());

                    // Fill other fields with defaults so nothing is null
                    dto.setCreditorName(
                            tx.getCreditorName() != null ? tx.getCreditorName() : "Generic Corp"
                    );

                    dto.setNetwork(
                            tx.getNetwork() != null ? tx.getNetwork() : "Visa"
                    );
                    dto.setMlDetected(ThreadLocalRandom.current().nextBoolean());
                    dto.setMlConfidence(ThreadLocalRandom.current().nextInt(80, 100));
                    dto.setAutoRuleCreated(ThreadLocalRandom.current().nextBoolean());
                    dto.setSanctionsMatch(ThreadLocalRandom.current().nextBoolean());
                    dto.setStructuring(ThreadLocalRandom.current().nextBoolean());
                    dto.setHighRiskCountry(ThreadLocalRandom.current().nextBoolean());
                    dto.setPep(ThreadLocalRandom.current().nextBoolean());
                    dto.setAmlRiskScore(ThreadLocalRandom.current().nextInt(50, 95));
                    dto.setAdverseMedia(ThreadLocalRandom.current().nextBoolean());
                    String[] mlAnalyses = {
                            "Detected unusual transaction pattern.",
                            "Transaction flagged for further investigation.",
                            "Pattern consistent with prior fraud cases.",
                            "Unusual geographic transaction detected."
                    };
                    dto.setMlAnalysis(mlAnalyses[ThreadLocalRandom.current().nextInt(mlAnalyses.length)]);

                    String[] amlStatuses = { "Review Required", "Cleared", "Escalated", "Pending Review" };
                    dto.setAmlScreeningStatus(amlStatuses[ThreadLocalRandom.current().nextInt(amlStatuses.length)]);

                    String[] kycStatuses = { "Verified", "Pending", "Rejected" };
                    dto.setKycStatus(kycStatuses[ThreadLocalRandom.current().nextInt(kycStatuses.length)]);

                    String[] sourcesVerified = { "Partial", "Full", "Unverified" };
                    dto.setSourceOfFundsVerified(sourcesVerified[ThreadLocalRandom.current().nextInt(sourcesVerified.length)]);

                    String[] patterns = {
                            "Within normal limits",
                            "Slight deviation from profile",
                            "Highly unusual pattern detected",
                            "Transaction matches high-risk profile"
                    };
                    dto.setTransactionPattern(patterns[ThreadLocalRandom.current().nextInt(patterns.length)]);

                    return dto;
                })
                .toList();

        // 3️⃣ Final map
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("fraudCount", fraudCount);
        result.put("suspiciousCount", suspiciousCount);
        result.put("suspiciousFiles", suspiciousFiles);

        return result;
    }



    public long getDistinctTypeAndStatusCount() {
        return fraudDetectionRepository.countDistinctTypeAndStatus();
    }
    public List<TypeCountProjection> getFraudTypeWithName() {
        return fraudDetectionRepository.countFraudTypeWithName();
    }
}
