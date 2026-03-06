package com.fisec_sse.service.DCdashboard;

import com.fisec_sse.dto.views.StatusUpdateEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class DashboardMetricsConsumer {

    private final DashboardMetricsService dashboardMetricsService;
    private final SimpMessagingTemplate messagingTemplate;

    public DashboardMetricsConsumer(
            DashboardMetricsService dashboardMetricsService,
            SimpMessagingTemplate messagingTemplate) {

        this.dashboardMetricsService = dashboardMetricsService;
        this.messagingTemplate = messagingTemplate;
    }

    @KafkaListener(
            topics = "transaction.status.updated",
            containerFactory = "dashboardKafkaListenerContainerFactory"
    )
    public void consume(StatusUpdateEvent event) {

        try {

            log.info("🔥 Dashboard Kafka event received: {}", event);

            dashboardMetricsService.handleStatusChange(
                    event.oldStatus(),
                    event.newStatus(),
                    event.amount(),
                    event.isNewTransaction()
            );

            log.info("📡 Sending dashboard WebSocket update");

            messagingTemplate.convertAndSend(
                    "/topic/dashboard",
                    dashboardMetricsService.getCurrentMetrics()
            );

        } catch (Exception e) {
            log.error("❌ Error processing dashboard event", e);
        }
    }
}