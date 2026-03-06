package com.fisec_sse.controller.checker;

import com.fisec_sse.dto.checker.CheckerApprovalRequest;
import com.fisec_sse.service.checker.CheckerApprovalService;
import com.fisec_sse.service.checker.CheckerSseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/checker")
public class CheckerController {

    @Autowired
    private CheckerApprovalService checkerApprovalService;

    @Autowired
    private CheckerSseService checkerSseService;

    // ============================================================
    // 🔥 APPROVE / REJECT
    // ============================================================
    @PostMapping("/approve")
    public ResponseEntity<String> approve(
            @RequestBody CheckerApprovalRequest request) {

        checkerApprovalService.processApproval(request);
        return ResponseEntity.ok("Checker decision processed");
    }

    // ============================================================
    // 🔥 REAL-TIME STREAM
    // ============================================================
    @GetMapping("/stream")
    public SseEmitter streamCheckerEvents() {
        return checkerSseService.subscribe();
    }

    // ============================================================
    // 🔥 FETCH PENDING FOR CHECKER (WITH partyType)
    // ============================================================
    @GetMapping("/pending")
    public ResponseEntity<List<Map<String, Object>>> getPendingTransactions() {

        List<Map<String, Object>> response =
                checkerApprovalService.getPendingForChecker();

        return ResponseEntity.ok(response);
    }


    @GetMapping("/review/{transactionId}")
    public ResponseEntity<?> getRepairView(
            @PathVariable Long transactionId) {

        return ResponseEntity.ok(
                checkerApprovalService.getRepairView(transactionId)
        );
    }
}