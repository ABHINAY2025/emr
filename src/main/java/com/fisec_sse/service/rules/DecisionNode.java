package com.fisec_sse.service.rules;

import com.fisec_sse.entity.GoldLayer1;

import java.util.function.Consumer;
import java.util.function.Predicate;

public class DecisionNode {

    // --- ADDED THIS FIELD to fix the compilation error ---
    public String ruleName;
    // -----------------------------------------------------

    public Predicate<GoldLayer1> condition;

    public DecisionNode trueNode;
    public DecisionNode falseNode;

    public Consumer<GoldLayer1> action;

    // Your existing empty constructor
    public DecisionNode(){}

    // Added a convenience constructor so you can easily assign names to rules
    public DecisionNode(String ruleName, Predicate<GoldLayer1> condition) {
        this.ruleName = ruleName;
        this.condition = condition;
    }

    public boolean evaluate(GoldLayer1 txn){

        if(condition == null) return false;

        try{
            return condition.test(txn);
        }catch(Exception e){
            // Logs could go here to catch null pointer exceptions inside conditions
            return false;
        }
    }
}