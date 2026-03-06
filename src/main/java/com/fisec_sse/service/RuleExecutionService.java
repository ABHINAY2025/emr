//package com.fisec_sse.service;
//
//import com.fasterxml.jackson.core.type.TypeReference;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.fisec_sse.dto.Rules.RuleExecutionResult;
//import com.fisec_sse.entity.GoldLayer1;
//import com.fisec_sse.entity.RuleEntity;
//import com.fisec_sse.entity.TransactionStatus;
//import com.fisec_sse.entity.ValidationErrorCode;
//import com.fisec_sse.repository.RuleRepository;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.lang.reflect.Field;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.util.List;
//import java.util.Map;
//
//@Service
//public class RuleExecutionService {
//
//    @Autowired
//    private RuleRepository ruleRepository;
//
//    @Autowired
//    private ObjectMapper objectMapper;
//
//    // ======================================================
//    // MASTER METHOD
//    // ======================================================
//    public RuleExecutionResult applyAllRules(GoldLayer1 txn) {
//
//        RuleExecutionResult result = new RuleExecutionResult();
//        result.setTransaction(txn);
//        result.setExecutionTime(LocalDateTime.now());
//        result.setTotalRulesEvaluated(0);
//        result.setTotalRulesApplied(0);
//
//        applyNetworkRules(txn, result);
//        applyBankRules(txn, result);
//        applyCustomerRules(txn, result);
//
//        return result;
//    }
//
//    // ======================================================
//    // NETWORK RULES (using type column)
//    // ======================================================
//    private void applyNetworkRules(GoldLayer1 txn, RuleExecutionResult result) {
//
//        List<RuleEntity> rules =
//                ruleRepository.findByTypeAndApprovalStatus("NETWORK", "approved");
//
//        processRules(txn, rules, result);
//    }
//
//    // ======================================================
//    // BANK RULES (filter by network inside JSON)
//    // ======================================================
//    private void applyBankRules(GoldLayer1 txn, RuleExecutionResult result) {
//
//        List<RuleEntity> rules =
//                ruleRepository.findApprovedBankRulesByNetwork(txn.getPaymentSystem());
//
//        processRules(txn, rules, result);
//    }
//
//    // ======================================================
//    // CUSTOMER RULES (using customer column)
//    // ======================================================
//    private void applyCustomerRules(GoldLayer1 txn, RuleExecutionResult result) {
//
//        List<RuleEntity> debtorRules =
//                ruleRepository.findByTypeAndCustomerAndApprovalStatus(
//                        "CUSTOMER",
//                        txn.getDbtrName(),
//                        "approved"
//                );
//
//        List<RuleEntity> creditorRules =
//                ruleRepository.findByTypeAndCustomerAndApprovalStatus(
//                        "CUSTOMER",
//                        txn.getCdtrName(),
//                        "approved"
//                );
//
//        processRules(txn, debtorRules, result);
//        processRules(txn, creditorRules, result);
//    }
//
//    // ======================================================
//    private void processRules(GoldLayer1 txn,
//                              List<RuleEntity> rules,
//                              RuleExecutionResult result) {
//
//        if (rules == null || rules.isEmpty()) return;
//
//        rules.sort((r1, r2) ->
//                getPriority(r2).compareTo(getPriority(r1)));
//
//        for (RuleEntity rule : rules) {
//
//            result.setTotalRulesEvaluated(
//                    result.getTotalRulesEvaluated() + 1
//            );
//
//            if (!isWithinValidity(rule)) continue;
//
//            if (evaluateConditions(txn, rule)) {
//
//                applyAction(txn, rule);
//
//                result.getAppliedRuleIds().add(rule.getRuleId());
//
//                // 🔥 FIX: ruleName now inside JSON
//                String ruleName =
//                        (String) rule.getRuleJson().get("ruleName");
//
//                result.getAppliedRuleNames().add(ruleName);
//
//                result.setTotalRulesApplied(
//                        result.getTotalRulesApplied() + 1
//                );
//
//                if (Boolean.TRUE.equals(rule.getRuleJson().get("replace"))) {
//                    break;
//                }
//            }
//        }
//    }
//
//    // ======================================================
//    // CONDITION EVALUATION
//    // ======================================================
//    private boolean evaluateConditions(GoldLayer1 txn, RuleEntity rule) {
//
//        try {
//
//            Object whenObj = rule.getRuleJson().get("when");
//            if (whenObj == null)
//                whenObj = rule.getRuleJson().get("conditions");
//
//            if (whenObj == null) return false;
//
//            List<Map<String, Object>> conditions =
//                    objectMapper.convertValue(
//                            whenObj,
//                            new TypeReference<>() {}
//                    );
//
//            if (conditions == null || conditions.isEmpty())
//                return false;
//
//            boolean result = true;
//
//            for (int i = 0; i < conditions.size(); i++) {
//
//                Map<String, Object> condition = conditions.get(i);
//
//                String field = normalizeField(
//                        String.valueOf(condition.get("field"))
//                );
//
//                String operator =
//                        String.valueOf(condition.get("operator"));
//
//                Object ruleValue = condition.get("value");
//                Object txnValue = getFieldValue(txn, field);
//
//                boolean current = compare(txnValue, operator, ruleValue);
//
//                if (i == 0) {
//                    result = current;
//                } else {
//                    String link =
//                            String.valueOf(condition.getOrDefault("linkOperator", "AND"));
//
//                    result = "OR".equalsIgnoreCase(link)
//                            ? result || current
//                            : result && current;
//                }
//            }
//
//            return result;
//
//        } catch (Exception e) {
//            return false;
//        }
//    }
//
//    // ======================================================
//    // ACTION APPLY
//    // ======================================================
//    private void applyAction(GoldLayer1 txn, RuleEntity rule) {
//
//        try {
//
//            Object thenObj = rule.getRuleJson().get("then");
//            if (thenObj == null)
//                thenObj = rule.getRuleJson().get("actions");
//
//            if (thenObj == null) return;
//
//            List<Map<String, Object>> actions =
//                    objectMapper.convertValue(
//                            thenObj,
//                            new TypeReference<>() {}
//                    );
//
//            if (actions == null || actions.isEmpty()) return;
//
//            Map<String, Object> action = actions.get(0);
//
//            String field = normalizeField(
//                    String.valueOf(action.get("field"))
//            );
//
//            Object value = action.get("value");
//
//            setFieldValue(txn, field, value);
//
//        } catch (Exception ignored) {}
//    }
//
//    // ======================================================
//    private boolean isWithinValidity(RuleEntity rule) {
//
//        try {
//
//            LocalDateTime now = LocalDateTime.now();
//            Map<String, Object> json = rule.getRuleJson();
//
//            if (json == null) return true;
//
//            String startStr = getDate(json, "startDate", "selectedStartDate");
//            String endStr = getDate(json, "endDate", "selectedEndDate");
//
//            if (startStr != null) {
//                LocalDateTime start = parseDate(startStr);
//                if (start != null && now.isBefore(start)) return false;
//            }
//
//            if (endStr != null) {
//                LocalDateTime end = parseDate(endStr);
//                if (end != null && now.isAfter(end)) return false;
//            }
//
//            return true;
//
//        } catch (Exception e) {
//            return false;
//        }
//    }
//
//    private String getDate(Map<String, Object> json, String k1, String k2) {
//        if (json.get(k1) != null) return json.get(k1).toString();
//        if (json.get(k2) != null) return json.get(k2).toString();
//        return null;
//    }
//
//    private LocalDateTime parseDate(String value) {
//        try {
//            return LocalDateTime.parse(value);
//        } catch (Exception e) {
//            try {
//                return LocalDate.parse(value).atStartOfDay();
//            } catch (Exception ex) {
//                return null;
//            }
//        }
//    }
//
//    private Integer getPriority(RuleEntity rule) {
//        try {
//            Object priority = rule.getRuleJson().get("priority");
//            return priority == null ? 1 :
//                    Integer.parseInt(priority.toString());
//        } catch (Exception e) {
//            return 1;
//        }
//    }
//
//    private String normalizeField(String field) {
//        return switch (field) {
//            case "Txn Amount" -> "amount";
//            case "Message ID" -> "msgId";
//            case "Customer Name" -> "dbtrName";
//            default -> field;
//        };
//    }
//
//    private Object getFieldValue(GoldLayer1 txn, String fieldName) {
//        try {
//            Field field = GoldLayer1.class.getDeclaredField(fieldName);
//            field.setAccessible(true);
//            return field.get(txn);
//        } catch (Exception e) {
//            return null;
//        }
//    }
//
//    private void setFieldValue(GoldLayer1 txn, String fieldName, Object value) {
//
//        try {
//
//            if ("status".equals(fieldName)) {
//
//                TransactionStatus newStatus =
//                        TransactionStatus.valueOf(value.toString());
//
//                txn.setStatus(newStatus);
//
//                switch (newStatus) {
//
//                    case SUSPICIOUS, FRAUD ->
//                            txn.setErrorReason(ValidationErrorCode.FRAUD_DETECTED);
//
//                    case REJECTED, ON_HOLD, REPAIR ->
//                            txn.setErrorReason(ValidationErrorCode.RULE_VIOLATION);
//
//                    default ->
//                            txn.setErrorReason(ValidationErrorCode.VALID);
//                }
//
//                return;
//            }
//
//            Field field = GoldLayer1.class.getDeclaredField(fieldName);
//            field.setAccessible(true);
//            field.set(txn, value);
//
//        } catch (Exception e) {
//            System.out.println("Set field error: " + e.getMessage());
//        }
//    }
//
//    private boolean compare(Object txnValue, String operator, Object ruleValue) {
//
//        if (txnValue == null || ruleValue == null) return false;
//
//        try {
//
//            switch (operator) {
//
//                case "=", "==", "===":
//                    return txnValue.toString().equals(ruleValue.toString());
//
//                case "!=":
//                    return !txnValue.toString().equals(ruleValue.toString());
//
//                case ">":
//                    return Double.parseDouble(txnValue.toString()) >
//                            Double.parseDouble(ruleValue.toString());
//
//                case "<":
//                    return Double.parseDouble(txnValue.toString()) <
//                            Double.parseDouble(ruleValue.toString());
//
//                case ">=":
//                    return Double.parseDouble(txnValue.toString()) >=
//                            Double.parseDouble(ruleValue.toString());
//
//                case "<=":
//                    return Double.parseDouble(txnValue.toString()) <=
//                            Double.parseDouble(ruleValue.toString());
//
//                default:
//                    return false;
//            }
//
//        } catch (Exception e) {
//            return false;
//        }
//    }
//}