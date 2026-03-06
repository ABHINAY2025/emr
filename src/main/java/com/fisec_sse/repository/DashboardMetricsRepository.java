package com.fisec_sse.repository;

import com.fisec_sse.entity.DashboardMetrics;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DashboardMetricsRepository
        extends JpaRepository<DashboardMetrics, Integer> {
}