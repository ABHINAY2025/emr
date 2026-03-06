package com.fisec_sse.service.rules;

import java.util.*;

public class RuleNormalizer {

    public static Map<String,Object> normalize(Map<String,Object> rule){

        if(rule == null) return null;

        Map<String,Object> normalized = new HashMap<>();

        List<Map<String,Object>> conditions = new ArrayList<>();
        List<Map<String,Object>> actions = new ArrayList<>();


        /* --------------------------------------------------
           1️⃣ SYSTEM RULES (already normalized)
        -------------------------------------------------- */

        if(rule.containsKey("conditions")){

            normalized.put("conditions", rule.get("conditions"));
            normalized.put("actions", rule.get("actions"));
            return normalized;
        }


        /* --------------------------------------------------
           2️⃣ CUSTOMER RULES
        -------------------------------------------------- */

        if("customer".equalsIgnoreCase(String.valueOf(rule.get("type")))){

            Map<String,Object> cond = new HashMap<>();

            cond.put("field", rule.get("when_field"));
            cond.put("operator", rule.get("when_operator"));
            cond.put("value", rule.get("when_value"));

            conditions.add(cond);

            Map<String,Object> act = new HashMap<>();

            act.put("field","status");
            act.put("value", rule.get("then_value"));

            actions.add(act);

            normalized.put("conditions", conditions);
            normalized.put("actions", actions);

            return normalized;
        }


        /* --------------------------------------------------
           3️⃣ BANK RULES
        -------------------------------------------------- */

        if("bank".equalsIgnoreCase(String.valueOf(rule.get("type")))){

            List<Map<String,Object>> when =
                    (List<Map<String,Object>>) rule.get("when");

            if(when != null){

                for(Map<String,Object> w : when){

                    String field =
                            w.get("ISOWhenField").toString();

                    String raw =
                            w.get("ISOWhenValue").toString();

                    String operator = "=";
                    String value = raw;

                    if(raw.startsWith(">=")){
                        operator = ">=";
                        value = raw.substring(2);
                    }
                    else if(raw.startsWith(">")){
                        operator = ">";
                        value = raw.substring(1);
                    }
                    else if(raw.startsWith("<=")){
                        operator = "<=";
                        value = raw.substring(2);
                    }
                    else if(raw.startsWith("<")){
                        operator = "<";
                        value = raw.substring(1);
                    }

                    Map<String,Object> cond = new HashMap<>();

                    cond.put("field", field);
                    cond.put("operator", operator);
                    cond.put("value", Double.parseDouble(value));

                    conditions.add(cond);
                }
            }

            Map<String,Object> act = new HashMap<>();

            act.put("field","status");
            act.put("value","SUSPICIOUS");

            actions.add(act);

            normalized.put("conditions", conditions);
            normalized.put("actions", actions);

            return normalized;
        }


        /* --------------------------------------------------
           4️⃣ NETWORK RULES
        -------------------------------------------------- */

        if("network".equalsIgnoreCase(String.valueOf(rule.get("type")))){

            if(rule.containsKey("BIC")){

                Map<String,Object> cond = new HashMap<>();

                cond.put("field","cdtrAgtBICFI");
                cond.put("operator","=");
                cond.put("value", rule.get("BIC"));

                conditions.add(cond);
            }

            Map<String,Object> act = new HashMap<>();

            act.put("field","status");
            act.put("value","VALIDATED");

            actions.add(act);

            normalized.put("conditions", conditions);
            normalized.put("actions", actions);

            return normalized;
        }


        /* --------------------------------------------------
           5️⃣ FRAUD RULES
        -------------------------------------------------- */

        if("FRAUD".equalsIgnoreCase(String.valueOf(rule.get("rule_type")))){

            Map<String,Object> act = new HashMap<>();

            act.put("field","status");
            act.put("value","SUSPICIOUS");

            actions.add(act);

            normalized.put("conditions", new ArrayList<>());
            normalized.put("actions", actions);

            return normalized;
        }


        /* --------------------------------------------------
           6️⃣ CORRECTION RULES (FULL SUPPORT)
        -------------------------------------------------- */

        if(rule.containsKey("correction_details")){

            Map<String,Object> corr =
                    (Map<String,Object>) rule.get("correction_details");

            Map<String,Object> match =
                    (Map<String,Object>) rule.get("match_criteria");

            /* BIC condition */

            Map<String,Object> bicCond = new HashMap<>();

            bicCond.put("field","cdtrAgtBICFI");
            bicCond.put("operator","=");
            bicCond.put("value", corr.get("wrong_value"));

            conditions.add(bicCond);


            /* AMOUNT TIERS */

            if(match != null && match.containsKey("when_then")){

                List<Map<String,Object>> tiers =
                        (List<Map<String,Object>>) match.get("when_then");

                for(Map<String,Object> tier : tiers){

                    String when = tier.get("when").toString();
                    String action = tier.get("action").toString();

                    String[] parts = when.split(" ");

                    if(parts.length == 3){

                        Map<String,Object> cond = new HashMap<>();

                        cond.put("field", parts[0]);
                        cond.put("operator", parts[1]);
                        cond.put("value",
                                Double.parseDouble(parts[2]));

                        conditions.add(cond);

                        Map<String,Object> act = new HashMap<>();

                        if("AUTO_CORRECT".equalsIgnoreCase(action)){

                            act.put("type","AUTO_CORRECT");
                            act.put("field","cdtrAgtBICFI");
                            act.put("value",
                                    corr.get("corrected_value"));

                        }
                        else if("BLOCK_TRANSACTION".equalsIgnoreCase(action)){

                            act.put("field","status");
                            act.put("value","BLOCKED");

                        }
                        else if("FLAG_FOR_REVIEW".equalsIgnoreCase(action)){

                            act.put("field","status");
                            act.put("value","SUSPICIOUS");

                        }
                        else{

                            act.put("field","status");
                            act.put("value","STP");

                        }

                        actions.add(act);
                    }
                }
            }

            normalized.put("conditions", conditions);
            normalized.put("actions", actions);

            return normalized;
        }

        return null;
    }
}