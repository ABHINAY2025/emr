package com.fisec_sse.projection;

import java.math.BigDecimal;

public interface FraudDetectionProjection {
    String getMsgId();
    String getCredtm(); // Will format later
    BigDecimal getAmount();
    String getDbtrName();
    String getDbtrStreetName();
    String getDbtrAcctId();
    String getCdtrName();
    String getCdtrStreetName();
    String getCdtrAcctId();
    String getDbtrAgtClrSysIdCode();
    String getCdtrAgtClrSysIdCode();
    String getDbtrAgtName();
    String getCdtrAgtName();
    String getFraudType();
}
