package com.fisec_sse.controller.maker;

import com.fisec_sse.service.maker.RejectedSseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
public class RejectedTransactionsController {

    @Autowired
    private RejectedSseService rejectedSseService;


    // 🔥 LIVE STREAM
    @GetMapping("/stream/repair-workflow")
    public SseEmitter streamRejectedTransactions() {
        return rejectedSseService.subscribe();
    }

    // 🔥 PAGINATED HISTORICAL FETCH
    @GetMapping("/api/maker/pending")
    public Page<Object> getPending(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return rejectedSseService.getPendingTransactions(page, size);
    }
}