package com.fisec_sse.service.rules;

import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.entity.TransactionStatus;

import java.util.List;
import java.util.Map;

public class FastRuleExecutor {

    private final List<Map<String,Object>> compiledRules;

    public FastRuleExecutor(List<Map<String,Object>> compiledRules){
        this.compiledRules = compiledRules;
    }

    public void execute(GoldLayer1 txn){

        for(Map<String,Object> rule : compiledRules){

            String field =
                    rule.get("field").toString();

            String operator =
                    rule.get("operator").toString();

            Object value =
                    rule.get("value");

            if(check(txn,field,operator,value)){

                String statusStr =
                        rule.get("status")
                                .toString()
                                .trim()
                                .toUpperCase();

                try{

                    TransactionStatus status =
                            TransactionStatus.valueOf(statusStr);

                    txn.setStatus(status);

                    return;

                }catch(Exception ex){

                    System.err.println(
                            "Invalid status -> "
                                    + statusStr
                    );
                }
            }
        }
    }

    private boolean check(GoldLayer1 txn,
                          String field,
                          String operator,
                          Object value){

        switch(field){

            case "amount":

                double ruleVal =
                        Double.parseDouble(value.toString());

                double txnVal = txn.getAmount().doubleValue();

                if(operator.equals(">")) return txnVal > ruleVal;
                if(operator.equals("<")) return txnVal < ruleVal;
                if(operator.equals("=")) return txnVal == ruleVal;

                break;

            case "currency":

                return txn.getCurrency()
                        .equals(value.toString());

            case "cashFlow":

                return txn.getCashFlow()
                        .equals(value.toString());
        }

        return false;
    }
}