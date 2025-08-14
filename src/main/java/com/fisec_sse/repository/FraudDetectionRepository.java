package com.fisec_sse.repository;

import com.fisec_sse.dto.TopTransactionProjection;
import com.fisec_sse.dto.TypeCountProjection;
import com.fisec_sse.projection.FraudDetectionProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.fisec_sse.entity.GoldLayer1;

import java.util.List;

public interface FraudDetectionRepository extends JpaRepository<GoldLayer1, Long> {

    @Query(value = """
    SELECT 
        g.msgid AS msgId,
        g.credtm AS credtm,
        g.amount AS amount,
        g.dbtr_nm AS dbtrName,
        g.dbtr_strtnm AS dbtrStreetName,
        g.dbtracct_id AS dbtrAcctId,
        g.cdtr_nm AS cdtrName,
        g.cdtr_strtnm AS cdtrStreetName,
        g.cdtracct_id AS cdtrAcctId,
        g.dbtragt_clrsysid_cd AS dbtrAgtClrSysIdCode,
        g.cdtragt_clrsysid_cd AS cdtrAgtClrSysIdCode,
        g.dbtragt_nm AS dbtrAgtName,
        g.cdtragt_nm AS cdtrAgtName,
        f.fraud_type AS fraudType
    FROM goldlayer1 g
    JOIN fraud_detections f ON g.msgid = f.msgid
    LIMIT :pageSize OFFSET (:pageNo - 1) * :pageSize
    """, nativeQuery = true)
    List<FraudDetectionProjection> findFraudTransactions(@Param("pageNo") int pageNo, @Param("pageSize") int pageSize);

    @Query(value = """
    SELECT COUNT(*) 
    FROM goldlayer1 g 
    JOIN fraud_detections f ON g.msgid = f.msgid
    """, nativeQuery = true)
    long countFraudTransactions();


    @Query(value = """
    SELECT 
        g.dbtr_nm AS customerName,
        g.cdtr_nm AS creditorName,
        g.payment_system As network,
        g.amount AS amount,
        f.msgid AS messageId,
        f.risk_score AS riskScoreValue,
        f.fraud_type AS typeAndStatus,
        f.detection_timestamp AS date
    FROM goldlayer1 g
    JOIN fraud_detections f 
        ON g.msgid = f.msgid
    ORDER BY f.anomaly_score DESC
    LIMIT 5
    """, nativeQuery = true)
    List<TopTransactionProjection> findTop5FraudTransactions();

    @Query(value = """
    SELECT COUNT(DISTINCT f.fraud_type) 
    FROM fraud_detections f
    """, nativeQuery = true)
    long countDistinctTypeAndStatus();

        @Query(value = """
        SELECT f.fraud_type AS typeName, COUNT(*) AS count
        FROM fraud_detections f
        GROUP BY f.fraud_type
        """, nativeQuery = true)
    List<TypeCountProjection> countFraudTypeWithName();
}
