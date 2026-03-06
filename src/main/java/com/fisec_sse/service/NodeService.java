package com.fisec_sse.service;

import com.fisec_sse.dto.node.NodeCreationResponse;
import com.fisec_sse.dto.node.NodeDeletionResponse;
import com.fisec_sse.entity.Node;
import com.fisec_sse.exception.NodeNotFoundException;
import com.fisec_sse.repository.NodeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.fisec_sse.exception.NodeAlreadyExistsException;
import com.fisec_sse.exception.ParentNodeNotFoundException;


import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class NodeService {

    @Autowired
    private NodeRepository nodeRepository;

    public NodeCreationResponse createNode(String nodeKey, String name, Double amount, String parentKey, String type) {

        // Check if node with same key already exists
        if (nodeRepository.findByNodeKey(nodeKey).isPresent()) {
            throw new NodeAlreadyExistsException("Node with key already exists: " + nodeKey);
        }

        Node parent = null;

        // If parentKey is provided, validate it and fetch the parent node
        if (parentKey != null && !parentKey.trim().isEmpty()) {
            parent = nodeRepository.findByNodeKey(parentKey)
                    .orElseThrow(() -> new ParentNodeNotFoundException("Parent node not found with key: " + parentKey));
        } else {
            amount = 100000.0; // Default amount for root nodes
        }

        // Create new Node entity
        Node node = new Node(nodeKey, name, amount, parent, type);
        node.setCreatedAt(Instant.now());

        // Calculate level
        int level = (parent != null && parent.getLevel() != null) ? parent.getLevel() + 1 : 1;
        node.setLevel(level);

        // Save node
        Node savedNode = nodeRepository.save(node);

        // Prepare response DTO
        NodeCreationResponse.NodeDetails details = new NodeCreationResponse.NodeDetails(
                savedNode.getNodeKey(),
                savedNode.getName(),
                savedNode.getAmount(),
                savedNode.getType(),
                savedNode.getParent() != null ? savedNode.getParent().getNodeKey() : null,
                savedNode.getLevel(),
                savedNode.getCreatedAt()
        );

        return new NodeCreationResponse(true, "Node created successfully", details);
    }






    public List<Node> getChildren(String parentKey) {
        return nodeRepository.findByParent_NodeKey(parentKey);
    }

    public NodeDeletionResponse deleteNodeByKey(String nodeKey) {
        Node node = nodeRepository.findByNodeKey(nodeKey)
                .orElseThrow(() -> new NodeNotFoundException("Node not found with key: " + nodeKey));

        List<String> childKeys = collectChildKeys(node);
        nodeRepository.delete(node); // cascade delete assumed

        return new NodeDeletionResponse(
                true,
                "Node deleted successfully",
                nodeKey,
                childKeys
        );
    }

    private List<String> collectChildKeys(Node node) {
        if (node.getChildren() == null || node.getChildren().isEmpty()) {
            return Collections.emptyList();
        }

        List<String> keys = new ArrayList<>();
        for (Node child : node.getChildren()) {
            keys.add(child.getNodeKey());
            keys.addAll(collectChildKeys(child));
        }
        return keys;
    }



    public Node getNodeByKey(String nodeKey) {
        return nodeRepository.findByNodeKey(nodeKey)
                .orElseThrow(() -> new RuntimeException("Node not found with key: " + nodeKey));
    }

    public List<Node> getAllNode() {
        return nodeRepository.findAll();
    }



    public NodeCreationResponse updateNode(String nodeKey, String name, Double amount, String type) {
        Node node = nodeRepository.findByNodeKey(nodeKey)
                .orElseThrow(() -> new NodeNotFoundException("Node not found with key: " + nodeKey));

        node.setName(name);
        node.setAmount(amount);
        node.setType(type);

        // Recalculate level in case parent's level changed
        Node parent = node.getParent();
        int level = (parent != null && parent.getLevel() != null) ? parent.getLevel() + 1 : 1;
        node.setLevel(level);

        node.setUpdatedAt(Instant.now());

        Node updated = nodeRepository.save(node);

        NodeCreationResponse.NodeDetails details = new NodeCreationResponse.NodeDetails(
                updated.getNodeKey(),
                updated.getName(),
                updated.getAmount(),
                updated.getType(),
                parent != null ? parent.getNodeKey() : null,
                updated.getLevel(),
                updated.getUpdatedAt()
        );

        return new NodeCreationResponse(true, "Node updated successfully", details);
    }




}


