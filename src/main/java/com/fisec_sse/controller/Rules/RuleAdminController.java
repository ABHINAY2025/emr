package com.fisec_sse.controller.Rules;


import com.fisec_sse.service.rules.TransactionReprocessingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class RuleAdminController {

    private final TransactionReprocessingService reprocessingService;

    @PostMapping("/reprocess-transactions")
    public String reprocess() {

        reprocessingService.reprocessTop100Transactions();

        return "Top 100 transactions reprocessed successfully";
    }
}