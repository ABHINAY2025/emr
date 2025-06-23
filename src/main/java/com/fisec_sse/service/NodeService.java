package com.fisec_sse.service;

import com.fisec_sse.entity.Node;
import com.fisec_sse.repository.NodeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NodeService {

    @Autowired
    private NodeRepository nodeRepository;

    public Node createNode(String nodeKey, String name, Double amount, String parentKey) {
        // Check for duplicate nodeKey
        if (nodeRepository.findByNodeKey(nodeKey).isPresent()) {
            throw new RuntimeException("Node with key already exists: " + nodeKey);
        }

        Node parent = null;

        // Check if it's a child node and assign parent
        if (parentKey != null && !parentKey.isEmpty()) {
            parent = nodeRepository.findByNodeKey(parentKey)
                    .orElseThrow(() -> new RuntimeException("Parent not found with key: " + parentKey));
        } else {
            // It's a root node, so override the amount with 100000
            amount = 100000.0;
        }

        Node node = new Node(nodeKey, name, amount, parent);
        return nodeRepository.save(node);
    }


    public List<Node> getChildren(String parentKey) {
        return nodeRepository.findByParent_NodeKey(parentKey);
    }

    public void deleteNodeByKey(String nodeKey) {
        Node node = nodeRepository.findByNodeKey(nodeKey)
                .orElseThrow(() -> new RuntimeException("Node not found with key: " + nodeKey));
        nodeRepository.delete(node); // children will also be deleted due to cascade
    }


    public Node getNodeByKey(String nodeKey) {
        return nodeRepository.findByNodeKey(nodeKey)
                .orElseThrow(() -> new RuntimeException("Node not found with key: " + nodeKey));
    }

    public List<Node> getAllNode() {
        return nodeRepository.findAll();
    }


}


