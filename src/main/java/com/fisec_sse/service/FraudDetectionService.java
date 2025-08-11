package com.fisec_sse.service;

import com.fisec_sse.dto.FraudDetectionDto;
import com.fisec_sse.dto.FraudDetectionResponse;
import com.fisec_sse.projection.FraudDetectionProjection;
import com.fisec_sse.repository.FraudDetectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FraudDetectionService {

    private final FraudDetectionRepository repository;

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
}
