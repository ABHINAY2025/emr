package com.fisec_sse.service.rules;

import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.entity.RuleEntity;
import com.fisec_sse.entity.TransactionStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

@Service
public class RuleGraphBuilder {

    public DecisionNode build(List<RuleEntity> rules) {

        DecisionNode root = null;
        DecisionNode lastRuleEntry = null;

        if (rules == null || rules.isEmpty()) {
            return new DecisionNode();
        }

        for (RuleEntity rule : rules) {

            try {

                Map<String, Object> json =
                        RuleNormalizer.normalize(rule.getRuleJson());

                if (json == null) continue;

                List<Map<String, Object>> conditions =
                        (List<Map<String, Object>>) json.get("conditions");

                List<Map<String, Object>> actions =
                        (List<Map<String, Object>>) json.get("actions");

                if (conditions == null || conditions.isEmpty()
                        || actions == null || actions.isEmpty()) {
                    continue;
                }

                DecisionNode ruleFirstNode = null;
                DecisionNode current = null;

                // -----------------------------
                // BUILD CONDITION CHAIN
                // -----------------------------
                for (Map<String, Object> cond : conditions) {

                    String field = cond.get("field").toString();
                    String operator = cond.get("operator").toString();
                    Object value = cond.get("value");

                    Predicate<GoldLayer1> predicate =
                            compilePredicate(field, operator, value);

                    DecisionNode node = new DecisionNode();

                    node.ruleName = rule.getRuleId();   // ⭐ FIX
                    node.condition = predicate;

                    if (ruleFirstNode == null) {

                        ruleFirstNode = node;
                        current = node;

                    } else {

                        current.trueNode = node;
                        current = node;

                    }
                }

                // -----------------------------
                // ATTACH ACTION
                // -----------------------------
                Map<String, Object> actionMap = actions.get(0);

                current.action = txn -> {

                    try {

                        String actionType =
                                actionMap.get("type") == null
                                        ? "SET_STATUS"
                                        : actionMap.get("type").toString();

                        if ("AUTO_CORRECT".equalsIgnoreCase(actionType)) {

                            String correctedValue =
                                    actionMap.get("value").toString();

                            txn.setCdtrAgtBICFI(correctedValue);

                            System.out.println(
                                    "Auto correction applied -> "
                                            + rule.getRuleId()
                                            + " | Txn: "
                                            + txn.getMsgId()
                            );

                            return;
                        }

                        String statusStr =
                                actionMap.get("value")
                                        .toString()
                                        .trim()
                                        .toUpperCase();

                        TransactionStatus newStatus =
                                TransactionStatus.valueOf(statusStr);

                        txn.setStatus(newStatus);

                        System.out.println(
                                "Rule Applied -> "
                                        + rule.getRuleId()
                                        + " | Txn: "
                                        + txn.getMsgId()
                                        + " | Status: "
                                        + newStatus
                        );

                    } catch (Exception ex) {

                        System.err.println(
                                "Invalid rule action in "
                                        + rule.getRuleId()
                        );
                    }
                };

                // -----------------------------
                // LINK RULE INTO DAG
                // -----------------------------
                if (root == null) {

                    root = ruleFirstNode;

                } else {

                    lastRuleEntry.falseNode = ruleFirstNode;

                }

                lastRuleEntry = ruleFirstNode;

            } catch (Exception e) {

                System.err.println(
                        "Error building rule "
                                + rule.getRuleId()
                );
            }
        }

        return root != null ? root : new DecisionNode();
    }

    private Predicate<GoldLayer1> compilePredicate(String field,
                                                   String operator,
                                                   Object value){

        switch(field){

            case "amount":

                BigDecimal ruleValue =
                        new BigDecimal(value.toString());

                if (">".equals(operator))
                    return txn -> txn.getAmount().compareTo(ruleValue) > 0;

                if (">=".equals(operator))
                    return txn -> txn.getAmount().compareTo(ruleValue) >= 0;

                if ("<".equals(operator))
                    return txn -> txn.getAmount().compareTo(ruleValue) < 0;

                if ("=".equals(operator))
                    return txn -> txn.getAmount().compareTo(ruleValue) == 0;

                break;

            case "currency":

                String currency = value.toString();

                return txn ->
                        currency.equalsIgnoreCase(txn.getCurrency());

            case "cashFlow":

                String flow = value.toString();

                return txn ->
                        flow.equalsIgnoreCase(txn.getCashFlow());

            case "paymentSystem":

                String system = value.toString();

                return txn ->
                        system.equalsIgnoreCase(txn.getPaymentSystem());

            case "chargeBearer":

                String charge = value.toString();

                return txn ->
                        charge.equalsIgnoreCase(txn.getChargeBearer());

            case "cdtrAgtBICFI":

                String bic = value.toString();

                return txn ->
                        bic.equalsIgnoreCase(txn.getCdtrAgtBICFI());
        }

        return txn -> false;
    }
}