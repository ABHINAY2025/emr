package com.fisec_sse.service;

import com.fisec_sse.dto.Notification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class NotificationService {

    public List<Notification> analyze(Map<String, Object> systemData) {
        List<Notification> list = new ArrayList<>();

        // Condition 1: Low cash reserves
        Double cashReserves = (Double) systemData.get("cashReserves");
        if (cashReserves != null && cashReserves < 1_000_000) {
            list.add(new Notification(
                    "warning",
                    "Liquidity Alert",
                    "Cash reserves below recommended threshold",
                    "Risk"
            ));
        }

        // Condition 2: Sync status
        if (Boolean.TRUE.equals(systemData.get("syncSuccess"))) {
            list.add(new Notification(
                    "info",
                    "Data Sync",
                    "Successfully synced with external systems",
                    "System"
            ));
        }

        // Condition 3: Transaction completed
        String lastTransactionStatus = (String) systemData.get("lastTransactionStatus");
        if ("COMPLETED".equals(lastTransactionStatus)) {
            list.add(new Notification(
                    "success",
                    "Transaction Completed",
                    "Latest transaction processed successfully",
                    "Transaction"
            ));
        }

        // ✅ Default fallback notification if none above matched
        if (list.isEmpty()) {
            list.add(new Notification(
                    "info",
                    "Status Update",
                    "No new alerts or notifications at this time",
                    "System"
            ));
        }

        return list;
    }
}
