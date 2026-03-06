package com.fisec_sse.service;

import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.repository.GoldLayer1Repo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class Pacs008Service {

    @Autowired
    private GoldLayer1Repo repo;

    public String generateByMsgId(String msgId) {

        GoldLayer1 tx = repo.findByMsgId(msgId)
                .orElseThrow(() ->
                        new RuntimeException("Transaction not found for MsgId: " + msgId)
                );

        return buildIsoXml(tx);
    }

    public String buildIsoXml(GoldLayer1 tx) {

        return """
<?xml version="1.0" encoding="UTF-8"?>
<Envelope xmlns="urn:swift:xsd:$ahV10">
  <AppHdr xmlns="urn:iso:std:iso:20022:tech:xsd:head.001.001.02">
    <Fr>
      <FIId>
        <FinInstnId>
          <BICFI>%s</BICFI>
        </FinInstnId>
      </FIId>
    </Fr>
    <To>
      <FIId>
        <FinInstnId>
          <BICFI>%s</BICFI>
        </FinInstnId>
      </FIId>
    </To>
    <BizMsgIdr>%s</BizMsgIdr>
    <MsgDefIdr>pacs.008.001.08</MsgDefIdr>
    <BizSvc>swift.cbprplus.02</BizSvc>
    <CreDt>%s</CreDt>
  </AppHdr>

  <Document xmlns="urn:iso:std:iso:20022:tech:xsd:pacs.008.001.08">
    <FIToFICstmrCdtTrf>

      <GrpHdr>
        <MsgId>%s</MsgId>
        <CreDtTm>%s</CreDtTm>
        <NbOfTxs>%s</NbOfTxs>
        <CtrlSum>%s</CtrlSum>

        <SttlmInf>
          <SttlmMtd>%s</SttlmMtd>
        </SttlmInf>
      </GrpHdr>

      <CdtTrfTxInf>

        <PmtId>
          <InstrId>%s</InstrId>
          <EndToEndId>%s</EndToEndId>
        </PmtId>

        <PmtTpInf>
          <CtgyPurp>
            <Cd>%s</Cd>
          </CtgyPurp>
        </PmtTpInf>

        <IntrBkSttlmAmt Ccy="%s">%s</IntrBkSttlmAmt>
        <IntrBkSttlmDt>%s</IntrBkSttlmDt>

        <ChrgBr>%s</ChrgBr>

        <Dbtr>
          <Nm>%s</Nm>
          <PstlAdr>
            <AdrLine>%s</AdrLine>
          </PstlAdr>
        </Dbtr>

        <DbtrAcct>
          <Id>
            <IBAN>%s</IBAN>
          </Id>
        </DbtrAcct>

        <DbtrAgt>
          <FinInstnId>
            <Nm>%s</Nm>
            <BICFI>%s</BICFI>
          </FinInstnId>
        </DbtrAgt>

        <Cdtr>
          <Nm>%s</Nm>
          <PstlAdr>
            <AdrLine>%s</AdrLine>
          </PstlAdr>
        </Cdtr>

        <CdtrAcct>
          <Id>
            <IBAN>%s</IBAN>
          </Id>
        </CdtrAcct>

        <CdtrAgt>
          <FinInstnId>
            <Nm>%s</Nm>
            <BICFI>%s</BICFI>
          </FinInstnId>
        </CdtrAgt>

        <RmtInf>
          <Ustrd>%s</Ustrd>
        </RmtInf>

        <SplmtryData>
          <PlcAndNm>%s</PlcAndNm>
          <Envlp>
            <Any>%s</Any>
          </Envlp>
        </SplmtryData>

      </CdtTrfTxInf>

    </FIToFICstmrCdtTrf>
  </Document>
</Envelope>
""".formatted(

                tx.getDbtrAgtBICFI(),         // From
                tx.getCdtrAgtBICFI(),         // To
                tx.getMsgId(),
                tx.getCredtm(),

                tx.getMsgId(),
                tx.getCredtm(),
                tx.getNboftxs(),
                tx.getAmount(),
                tx.getSttlmMtd(),

                tx.getMsgId(),
                tx.getEndToEndId(),
                tx.getPurpCtgyPurpCd(),

                tx.getCurrency(),
                tx.getAmount(),
                tx.getCredtm().toLocalDate(),
                tx.getChargeBearer(),

                tx.getDbtrName(),
                tx.getDbtrStreetName(),
                tx.getDbtrAcctId(),
                tx.getDbtrAgtName(),
                tx.getDbtrAgtBICFI(),

                tx.getCdtrName(),
                tx.getCdtrStreetName(),
                tx.getCdtrAcctId(),
                tx.getCdtrAgtName(),
                tx.getCdtrAgtBICFI(),

                tx.getRmtInfUstrd(),
                tx.getSplmtryDataPlcAndId(),
                tx.getSplmtryDataEnvlpAny()
        );
    }
}