package com.fisec_sse.controller;

import com.fisec_sse.entity.DashboardMetrics;
import com.fisec_sse.service.DCdashboard.DashboardMetricsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/dashboard")
@Slf4j
public class DashboardController {

    private final DashboardMetricsService service;
    private final SimpMessagingTemplate messagingTemplate;

    // =====================================================
    // 1️⃣ Get Current Metrics (REST Only)
    // =====================================================
    @GetMapping
    public DashboardMetrics getMetrics() {

        DashboardMetrics metrics = service.getCurrentMetrics();

        log.info("📊 Dashboard metrics requested via REST");

        return metrics;
    }

    // =====================================================
    // 2️⃣ Initialize Dashboard (Push + Return)
    // =====================================================
    @GetMapping("/init")
    public DashboardMetrics initialize() {

        DashboardMetrics metrics = service.getCurrentMetrics();

        System.out.print("🚀 Initializing dashboard and pushing metrics");

        messagingTemplate.convertAndSend(
                "/topic/dashboard",
                metrics
        );

        return metrics;
    }

    // =====================================================
    // 3️⃣ Manual Push Current Metrics
    // =====================================================
    @GetMapping("/refresh")
    public String refresh() {

        DashboardMetrics metrics = service.getCurrentMetrics();

        messagingTemplate.convertAndSend(
                "/topic/dashboard",
                metrics
        );

        System.out.print("🔄 Dashboard metrics manually refreshed");

        return "Dashboard refreshed";
    }

    // =====================================================
    // 4️⃣ Simple WebSocket Test
    // =====================================================
    @GetMapping("/push")
    public String pushTest() {

        messagingTemplate.convertAndSend(
                "/topic/dashboard",
                "Hello from backend"
        );

        System.out.print("📡 Test message pushed to dashboard");

        return "Test message pushed";
    }
}