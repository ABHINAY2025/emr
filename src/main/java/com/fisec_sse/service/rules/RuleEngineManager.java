package com.fisec_sse.service.rules;

import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.entity.RuleEntity;
import com.fisec_sse.repository.RuleRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class RuleEngineManager {

    private final AtomicReference<DecisionNode> activeGraph =
            new AtomicReference<>();

    private final RuleGraphBuilder graphBuilder;
    private final RuleRepository ruleRepository;

    public RuleEngineManager(RuleGraphBuilder graphBuilder,
                             RuleRepository ruleRepository){

        this.graphBuilder = graphBuilder;
        this.ruleRepository = ruleRepository;

        reloadRules();
    }

    public void reloadRules(){

        List<RuleEntity> rules =
                ruleRepository.findByApprovalStatus("approved");

        DecisionNode newGraph =
                graphBuilder.build(rules);

        activeGraph.set(newGraph);
    }

    public List<String> evaluate(GoldLayer1 txn){

        DecisionNode graph = activeGraph.get();

        List<String> rulesApplied = new ArrayList<>();

        DAGExecutor.execute(graph, txn, rulesApplied);

        return rulesApplied;
    }
}