package com.fisec_sse.repository;

import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.entity.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface GoldLayer1Repo extends JpaRepository<GoldLayer1, Long> {

        // =========================================================================================
        // ✅ BASIC EXTRACTION METHODS (YOUR EXISTING METHODS)
        // =========================================================================================

        List<GoldLayer1> findByCredtmBetween(LocalDateTime startOfDay, LocalDateTime endOfDay);

        List<GoldLayer1> findByCdtrName(String counterpartyName);


        // =========================================================================================
        // ✅ 1️⃣ CASH POOLING SUMMARY (AGGREGATED)
        // =========================================================================================
        @Query(value = """
        SELECT 
            cdtracct_id AS masterAccount,
            currency,
            SUM(amount) AS balance,
            SUM(CASE WHEN cash_flow = 'inflow' THEN amount ELSE 0 END) AS totalInflow,
            SUM(CASE WHEN cash_flow = 'outflow' THEN amount ELSE 0 END) AS totalOutflow,
            (SUM(CASE WHEN cash_flow = 'inflow' THEN amount ELSE 0 END) -
             SUM(CASE WHEN cash_flow = 'outflow' THEN amount ELSE 0 END)) AS netCashFlow,
            MAX(status) AS status,
            MAX(credtm) AS lastUpdated
        FROM public.goldlayer1
        GROUP BY cdtracct_id, currency
        ORDER BY SUM(amount) DESC
        LIMIT 10
        """, nativeQuery = true)
        List<Map<String, Object>> findCashPoolingSummary();


        // =========================================================================================
        // ✅ 2️⃣ CASH SWEEP SUMMARY (AGGREGATED)
        // =========================================================================================
        @Query(value = """
        SELECT 
            cdtracct_id AS masterAccount,
            currency,
            CASE 
                WHEN COUNT(DISTINCT cash_flow) > 1 THEN 'Bi-Directional'
                WHEN MAX(cash_flow) = 'inflow' THEN 'Inward'
                WHEN MAX(cash_flow) = 'outflow' THEN 'Outward'
                ELSE 'Unknown'
            END AS sweepDirection,
            SUM(CASE WHEN cash_flow = 'inflow' THEN amount ELSE 0 END) AS totalInflow,
            SUM(CASE WHEN cash_flow = 'outflow' THEN amount ELSE 0 END) AS totalOutflow,
            (SUM(CASE WHEN cash_flow = 'inflow' THEN amount ELSE 0 END) -
             SUM(CASE WHEN cash_flow = 'outflow' THEN amount ELSE 0 END)) AS netFlow,
            MAX(status) AS status,
            MAX(credtm) AS lastSweepDate
        FROM public.goldlayer1
        GROUP BY cdtracct_id, currency
        ORDER BY MAX(credtm) DESC
        LIMIT 10
        """, nativeQuery = true)
        List<Map<String, Object>> findCashSweepSummary();


        // =========================================================================================
        // ✅ 3️⃣ RESERVE SUMMARY (AGGREGATED)
        // =========================================================================================
        @Query(value = """
        SELECT 
            cdtracct_id AS masterAccount,
            currency,
            SUM(amount) AS reservedAmount,
            SUM(CASE WHEN cash_flow = 'inflow' THEN amount ELSE 0 END) AS totalInflow,
            SUM(CASE WHEN cash_flow = 'outflow' THEN amount ELSE 0 END) AS totalOutflow,
            (SUM(CASE WHEN cash_flow = 'inflow' THEN amount ELSE 0 END) -
             SUM(CASE WHEN cash_flow = 'outflow' THEN amount ELSE 0 END)) AS netCashFlow,
            MAX(status) AS status,
            MAX(credtm) AS lastUpdated
        FROM public.goldlayer1
        GROUP BY cdtracct_id, currency
        ORDER BY SUM(amount) DESC
        LIMIT 5
        """, nativeQuery = true)
        List<Map<String, Object>> findReserveSummary();

@Query(value = """
    SELECT 
        msgid AS msgId,
        dbtr_nm AS debtorName,
        cdtr_nm AS creditorName,
        payment_system AS clearingNetwork,
        cash_flow AS cashFlow,
        status AS status,
        credtm AS settlementDate
    FROM public.goldlayer1
    ORDER BY id ASC
    LIMIT 10
    """, nativeQuery = true)
        List<Map<String, Object>> fetchTransactionView();

        boolean existsByMsgId(String msgId);

        List<GoldLayer1> findByStatus(TransactionStatus status);


        boolean existsByMsgIdAndIdNot(String msgId, Long id);

        List<GoldLayer1> findByStatusIsNullOrStatus(TransactionStatus status);

//        GoldLayer1 findByMsgId(String msgId);

        Optional<GoldLayer1> findByMsgId(String msgId);

        Page<GoldLayer1> findByStatusIn(
                List<TransactionStatus> statuses,
                Pageable pageable
        );

        List<GoldLayer1> findByStatusIn(List<TransactionStatus> statuses);



        @Query("""
SELECT g.status, COUNT(g)
FROM GoldLayer1 g
GROUP BY g.status
""")
        List<Object[]> countByStatus();


        @Query("""
    SELECT t.status, COUNT(t), COALESCE(SUM(t.amount), 0)
    FROM GoldLayer1 t
    GROUP BY t.status
""")
        List<Object[]> aggregateByStatus();

        @Query("""
    SELECT COUNT(t), COALESCE(SUM(t.amount), 0)
    FROM GoldLayer1 t
""")
        Object[] aggregateTotal();

        List<GoldLayer1> findTop100ByOrderByIdDesc();





        @Modifying
        @Query(value = """
        INSERT INTO unified_transactions (
            msgid,
            credtm,
            nboftxs,
            sttlmmtd,
            endtoendid,
            amount,
            currency,
            payment_system,
            cash_flow,
            status,
            error_reason
        )
        VALUES (
            :msgId,
            :credtm,
            :nboftxs,
            :sttlmmtd,
            :endToEndId,
            :amount,
            :currency,
            :paymentSystem,
            :cashFlow,
            :status,
            :errorReason
        )
        ON CONFLICT (msgid)
        DO UPDATE SET
            status = EXCLUDED.status,
            error_reason = EXCLUDED.error_reason
        """,
                nativeQuery = true)
        void upsertTransaction(
                @Param("msgId") String msgId,
                @Param("credtm") LocalDateTime credtm,
                @Param("nboftxs") Integer nboftxs,
                @Param("sttlmmtd") String sttlmmtd,
                @Param("endToEndId") String endToEndId,
                @Param("amount") BigDecimal amount,
                @Param("currency") String currency,
                @Param("paymentSystem") String paymentSystem,
                @Param("cashFlow") String cashFlow,
                @Param("status") String status,
                @Param("errorReason") String errorReason
        );



}

