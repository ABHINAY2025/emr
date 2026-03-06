package com.fisec_sse.service.DCdashboard;

import com.fisec_sse.entity.DashboardMetrics;
import com.fisec_sse.entity.TransactionStatus;
import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.repository.DashboardMetricsRepository;
import com.fisec_sse.repository.GoldLayer1Repo;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.OptimisticLockException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardMetricsService {

    private final DashboardMetricsRepository repo;
    private final GoldLayer1Repo txnRepo;

    private static final BigDecimal ONE_CRORE =
            new BigDecimal("10000000");

    private static final BigDecimal TEN_LAKH =
            new BigDecimal("1000000");

    // =====================================================
    // 1️⃣ Ensure metrics row exists
    // =====================================================
    @PostConstruct
    @Transactional
    public void initializeIfEmpty() {

        if (repo.count() == 0) {

            log.info("🚀 Creating dashboard_metrics row...");

            repo.save(DashboardMetrics.builder()
                    .id(1)
                    .totalTransactions(0L)
                    .totalAmount(BigDecimal.ZERO)
                    .stpTransactions(0L)
                    .stpAmount(BigDecimal.ZERO)
                    .repairedTransactions(0L)
                    .repairedAmount(BigDecimal.ZERO)
                    .repairPendingTransactions(0L)
                    .repairPendingAmount(BigDecimal.ZERO)
                    .fraudTransactions(0L)
                    .fraudAmount(BigDecimal.ZERO)
                    .suspiciousTransactions(0L)
                    .suspiciousAmount(BigDecimal.ZERO)
                    .autoCorrectedTransactions(0L)
                    .autoCorrectedAmount(BigDecimal.ZERO)
                    .onHoldTransactions(0L)
                    .onHoldAmount(BigDecimal.ZERO)
                    .tier1Transactions(0L)
                    .tier2Transactions(0L)
                    .tier3Transactions(0L)
                    .version(0L)
                    .build());

            log.info("✅ dashboard_metrics row created");
        }
    }

    // =====================================================
    // 2️⃣ HISTORICAL LOAD AT STARTUP
    // =====================================================
    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void loadHistoricalData() {

        log.info("📊 Loading historical dashboard metrics from GoldLayer1...");

        DashboardMetrics m = repo.findById(1).orElseThrow();

        resetMetrics(m);

        List<GoldLayer1> allTransactions = txnRepo.findAll();

        for (GoldLayer1 txn : allTransactions) {

            BigDecimal amount =
                    txn.getAmount() == null ? BigDecimal.ZERO : txn.getAmount();

            TransactionStatus status = txn.getStatus();

            m.setTotalTransactions(
                    safeIncrement(m.getTotalTransactions()));

            m.setTotalAmount(
                    m.getTotalAmount().add(amount));

            incrementStatus(m, status, amount);
            incrementTier(m, amount);
        }

        repo.save(m);

        log.info("✅ Historical metrics loaded. Total records: {}",
                allTransactions.size());
    }

    // =====================================================
    // 3️⃣ LIVE KAFKA INCREMENTAL UPDATE
    // =====================================================
    public void handleStatusChange(
            TransactionStatus oldStatus,
            TransactionStatus newStatus,
            BigDecimal amount,
            boolean isNewTransaction
    ) {

        int retry = 0;

        while (retry < 3) {
            try {
                updateMetrics(oldStatus, newStatus, amount, isNewTransaction);
                return;
            } catch (OptimisticLockException e) {
                retry++;
                if (retry >= 3) {
                    throw e;
                }
            }
        }
    }

    @Transactional
    protected void updateMetrics(
            TransactionStatus oldStatus,
            TransactionStatus newStatus,
            BigDecimal amount,
            boolean isNewTransaction
    ) {

        DashboardMetrics m = repo.findById(1).orElseThrow();

        if (isNewTransaction) {
            m.setTotalTransactions(
                    safeIncrement(m.getTotalTransactions()));
            m.setTotalAmount(
                    m.getTotalAmount().add(amount));
            incrementTier(m, amount);
        }

        if (oldStatus != null) {
            decrementStatus(m, oldStatus, amount);
        }

        incrementStatus(m, newStatus, amount);

        repo.save(m);

        log.info("📊 Dashboard metrics updated (LIVE)");
    }

    // =====================================================
    // RESET
    // =====================================================
    private void resetMetrics(DashboardMetrics m) {

        m.setTotalTransactions(0L);
        m.setTotalAmount(BigDecimal.ZERO);
        m.setStpTransactions(0L);
        m.setStpAmount(BigDecimal.ZERO);
        m.setRepairedTransactions(0L);
        m.setRepairedAmount(BigDecimal.ZERO);
        m.setRepairPendingTransactions(0L);
        m.setRepairPendingAmount(BigDecimal.ZERO);
        m.setFraudTransactions(0L);
        m.setFraudAmount(BigDecimal.ZERO);
        m.setSuspiciousTransactions(0L);
        m.setSuspiciousAmount(BigDecimal.ZERO);
        m.setAutoCorrectedTransactions(0L);
        m.setAutoCorrectedAmount(BigDecimal.ZERO);
        m.setOnHoldTransactions(0L);
        m.setOnHoldAmount(BigDecimal.ZERO);
        m.setTier1Transactions(0L);
        m.setTier2Transactions(0L);
        m.setTier3Transactions(0L);
    }

    // =====================================================
    // STATUS INCREMENT / DECREMENT
    // =====================================================

    private void incrementStatus(DashboardMetrics m,
                                 TransactionStatus status,
                                 BigDecimal amount) {

        if (status == null) return;

        switch (status) {

            case STP -> {
                m.setStpTransactions(safeIncrement(m.getStpTransactions()));
                m.setStpAmount(m.getStpAmount().add(amount));
            }

            case REPAIRED -> {
                m.setRepairedTransactions(safeIncrement(m.getRepairedTransactions()));
                m.setRepairedAmount(m.getRepairedAmount().add(amount));
            }

            case BIC_PENDING_CORRECTION,
                 BIC_CORRECTED_PENDING_APPROVAL -> {
                m.setRepairPendingTransactions(safeIncrement(m.getRepairPendingTransactions()));
                m.setRepairPendingAmount(m.getRepairPendingAmount().add(amount));
            }

            case FRAUD -> {
                m.setFraudTransactions(safeIncrement(m.getFraudTransactions()));
                m.setFraudAmount(m.getFraudAmount().add(amount));
            }

            case SUSPICIOUS -> {
                m.setSuspiciousTransactions(safeIncrement(m.getSuspiciousTransactions()));
                m.setSuspiciousAmount(m.getSuspiciousAmount().add(amount));
            }

            case AUTO_CORRECTED -> {
                m.setAutoCorrectedTransactions(safeIncrement(m.getAutoCorrectedTransactions()));
                m.setAutoCorrectedAmount(m.getAutoCorrectedAmount().add(amount));
            }

            case ON_HOLD -> {
                m.setOnHoldTransactions(safeIncrement(m.getOnHoldTransactions()));
                m.setOnHoldAmount(m.getOnHoldAmount().add(amount));
            }
        }
    }

    private void decrementStatus(DashboardMetrics m,
                                 TransactionStatus status,
                                 BigDecimal amount) {

        if (status == null) return;

        switch (status) {

            case STP -> {
                m.setStpTransactions(safeDecrement(m.getStpTransactions()));
                m.setStpAmount(m.getStpAmount().subtract(amount));
            }

            case REPAIRED -> {
                m.setRepairedTransactions(safeDecrement(m.getRepairedTransactions()));
                m.setRepairedAmount(m.getRepairedAmount().subtract(amount));
            }

            case BIC_PENDING_CORRECTION,
                 BIC_CORRECTED_PENDING_APPROVAL -> {
                m.setRepairPendingTransactions(safeDecrement(m.getRepairPendingTransactions()));
                m.setRepairPendingAmount(m.getRepairPendingAmount().subtract(amount));
            }

            case FRAUD -> {
                m.setFraudTransactions(safeDecrement(m.getFraudTransactions()));
                m.setFraudAmount(m.getFraudAmount().subtract(amount));
            }

            case SUSPICIOUS -> {
                m.setSuspiciousTransactions(safeDecrement(m.getSuspiciousTransactions()));
                m.setSuspiciousAmount(m.getSuspiciousAmount().subtract(amount));
            }

            case AUTO_CORRECTED -> {
                m.setAutoCorrectedTransactions(safeDecrement(m.getAutoCorrectedTransactions()));
                m.setAutoCorrectedAmount(m.getAutoCorrectedAmount().subtract(amount));
            }

            case ON_HOLD -> {
                m.setOnHoldTransactions(safeDecrement(m.getOnHoldTransactions()));
                m.setOnHoldAmount(m.getOnHoldAmount().subtract(amount));
            }
        }
    }

    // =====================================================
    // TIER
    // =====================================================
    private void incrementTier(DashboardMetrics m,
                               BigDecimal amount) {

        if (amount.compareTo(ONE_CRORE) >= 0) {
            m.setTier1Transactions(safeIncrement(m.getTier1Transactions()));
        } else if (amount.compareTo(TEN_LAKH) >= 0) {
            m.setTier2Transactions(safeIncrement(m.getTier2Transactions()));
        } else {
            m.setTier3Transactions(safeIncrement(m.getTier3Transactions()));
        }
    }

    private Long safeIncrement(Long value) {
        return value == null ? 1L : value + 1;
    }

    private Long safeDecrement(Long value) {
        if (value == null || value <= 0) return 0L;
        return value - 1;
    }

    public DashboardMetrics getCurrentMetrics() {
        return repo.findById(1).orElse(null);
    }
}