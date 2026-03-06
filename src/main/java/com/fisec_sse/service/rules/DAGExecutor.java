package com.fisec_sse.service.rules;

import com.fisec_sse.entity.GoldLayer1;
import java.util.List;

public class DAGExecutor {

    public static void execute(DecisionNode root,
                               GoldLayer1 txn,
                               List<String> rulesApplied) {

        DecisionNode node = root;

        while (node != null) {

            boolean result = false;

            if (node.condition != null) {
                result = node.condition.test(txn);
            }

            if (node.ruleName != null) {

                if (result) {
                    rulesApplied.add(node.ruleName + " → PASSED");
                } else {
                    rulesApplied.add(node.ruleName + " → FAILED");
                }
            }

            if (result) {

                if (node.action != null) {

                    node.action.accept(txn);

                    rulesApplied.add(
                            "ACTION TRIGGERED BY → " + node.ruleName
                    );

                    return;
                }

                node = node.trueNode;

            } else {

                node = node.falseNode;
            }
        }
    }
}