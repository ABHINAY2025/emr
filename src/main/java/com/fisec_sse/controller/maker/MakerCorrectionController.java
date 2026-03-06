package com.fisec_sse.controller.maker;

import com.fisec_sse.dto.maker.*;
import com.fisec_sse.service.maker.MakerCorrectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/maker")
public class MakerCorrectionController {

    @Autowired
    private MakerCorrectionService makerCorrectionService;

    @PostMapping("/bic/correct")
    public ResponseEntity<?> correctBic(
            @RequestBody BicCorrectionRequest request) {

        makerCorrectionService.correctBic(request);
        return ResponseEntity.ok("BIC corrected and reprocessed");
    }

    @PostMapping("/bic/suggest")
    public ResponseEntity<BicSuggestResponse> suggestBic(
            @RequestBody BicSuggestRequest request) {

        return ResponseEntity.ok(
                makerCorrectionService.suggestBic(
                        request.getTransactionId(),
                        request.getPartyType()
                )
        );
    }

    // 🔥 REPAIR VIEW
    @GetMapping("/repair/view/{transactionId}/{partyType}")
    public ResponseEntity<MakerRepairViewResponse> getRepairView(
            @PathVariable Long transactionId,
            @PathVariable String partyType) {

        return ResponseEntity.ok(
                makerCorrectionService.getRepairView(transactionId, partyType)
        );
    }
}