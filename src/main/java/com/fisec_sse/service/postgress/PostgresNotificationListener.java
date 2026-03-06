package com.fisec_sse.service.postgress;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fisec_sse.entity.RuleEntity;
import com.fisec_sse.service.DCdashboard.DashboardSsePublisher;
import com.fisec_sse.service.rules.RuleService;
import com.fisec_sse.service.rules.RuleSsePublisher;
import org.postgresql.PGConnection;
import org.postgresql.PGNotification;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;
import java.util.Map;

@Component
public class PostgresNotificationListener {

    private final DataSource dataSource;
    private final RuleSsePublisher rulePublisher;
    private final DashboardSsePublisher dashboardPublisher;
    private final RuleService ruleService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public PostgresNotificationListener(
            DataSource dataSource,
            RuleSsePublisher rulePublisher,
            DashboardSsePublisher dashboardPublisher,
            RuleService ruleService) {

        this.dataSource = dataSource;
        this.rulePublisher = rulePublisher;
        this.dashboardPublisher = dashboardPublisher;
        this.ruleService = ruleService;
    }

    // ======================================================
    // START LISTENING AFTER SPRING STARTUP
    // ======================================================

    @PostConstruct
    public void startListening() {

        Thread listenerThread = new Thread(() -> {

            try (Connection connection = dataSource.getConnection()) {

                PGConnection pgConnection = connection.unwrap(PGConnection.class);

                Statement stmt = connection.createStatement();
                stmt.execute("LISTEN rule_changes");

                System.out.println("✅ Listening for PostgreSQL rule_changes notifications...");

                while (true) {

                    PGNotification[] notifications = pgConnection.getNotifications();

                    if (notifications != null) {

                        for (PGNotification notification : notifications) {

                            String payload = notification.getParameter();

                            System.out.println("📡 Rule DB change detected: " + payload);

                            try {

                                Map<String, Object> data =
                                        objectMapper.readValue(payload, Map.class);

                                String ruleId = (String) data.get("ruleId");

                                // ======================================================
                                // FETCH FULL RULE
                                // ======================================================

                                RuleEntity rule = ruleService.getRuleById(ruleId);

                                // ======================================================
                                // STREAM RULE UPDATE
                                // ======================================================

                                rulePublisher.publishRuleUpdate(rule);

                                // ======================================================
                                // STREAM DASHBOARD UPDATE
                                // ======================================================

                                dashboardPublisher.publishMetrics(
                                        ruleService.getDashboardMetrics()
                                );

                            } catch (Exception ex) {
                                System.err.println("❌ Failed processing notification payload");
                                ex.printStackTrace();
                            }
                        }
                    }

                    // small delay to prevent CPU spinning
                    Thread.sleep(300);
                }

            } catch (Exception e) {
                System.err.println("❌ PostgreSQL LISTEN failed");
                e.printStackTrace();
            }

        });

        listenerThread.setName("postgres-rule-listener");
        listenerThread.setDaemon(true);
        listenerThread.start();
    }
}