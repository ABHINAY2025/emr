package com.fisec_sse.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import com.fisec_sse.entity.TransactionStatus;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "unified_transactions", schema = "public")
@Data
public class GoldLayer1 {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @Column(name = "msgid")
    private String msgId;

    @Column(name = "credtm")
    private LocalDateTime credtm;

    @Column(name = "nboftxs")
    private Integer nboftxs;

    @Column(name = "sttlmmtd")
    private String sttlmMtd;

    @Column(name = "endtoendid")
    private String endToEndId;

    @Column(name = "amount")
    private BigDecimal amount;

    @Column(name = "currency")
    private String currency;

    @Column(name = "chargebearer")
    private String chargeBearer;

    @Column(name = "rmtinf_ustrd")
    private String rmtInfUstrd;

    @Column(name = "purp_ctgypurp_cd")
    private String purpCtgyPurpCd;

    @Column(name = "splmtrydata_plcandid")
    private String splmtryDataPlcAndId;

    @Column(name = "splmtrydata_envlp_any")
    private String splmtryDataEnvlpAny;

    @Column(name = "payment_system")
    private String paymentSystem;

    @Column(name = "outflowtype")
    private String outflowType;

    @Column(name = "dbtr_nm")
    private String dbtrName;

    @Column(name = "dbtr_strtnm")
    private String dbtrStreetName;

    @Column(name = "dbtragt_nm")
    private String dbtrAgtName;

    @Column(name = "dbtragt_bicfi")
    private String dbtrAgtBICFI;

    @Column(name = "dbtragt_clrsysid_cd")
    private String dbtrAgtClrSysIdCode;

    @Column(name = "dbtragt_mbid")
    private String dbtrAgtMBID;

    @Column(name = "dbtracct_id")
    private String dbtrAcctId;

    @Column(name = "cdtr_nm")
    private String cdtrName;

    @Column(name = "cdtr_strtnm")
    private String cdtrStreetName;

    @Column(name = "cdtragt_nm")
    private String cdtrAgtName;

    @Column(name = "cdtragt_bicfi")
    private String cdtrAgtBICFI;

    @Column(name = "cdtragt_clrsysid_cd")
    private String cdtrAgtClrSysIdCode;

    @Column(name = "cdtragt_mbid")
    private String cdtrAgtMBID;

    @Column(name = "cdtracct_id")
    private String cdtrAcctId;

    @Column(name = "cash_flow")
    private String cashFlow;

    @Column(name = "cashoutflows")
    private String cashOutflows;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private TransactionStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "error_reason", nullable = false)
    private ValidationErrorCode errorReason = ValidationErrorCode.VALID;


}
