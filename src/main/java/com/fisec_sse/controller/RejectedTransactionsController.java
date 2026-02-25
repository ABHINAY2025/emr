package com.fisec_sse.controller;

import com.fisec_sse.service.RejectedSseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
public class RejectedTransactionsController {

    @Autowired
    private RejectedSseService rejectedSseService;

    @GetMapping("/stream/rejected")
    public SseEmitter streamRejectedTransactions() {
        return rejectedSseService.subscribe();
    }
}