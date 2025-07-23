package com.fisec_sse.controller;

import com.fisec_sse.dto.*;
import com.fisec_sse.dto.DTOwrapperNodes;
import com.fisec_sse.entity.Node;
import com.fisec_sse.exception.NodeNotFoundException;
import com.fisec_sse.service.NodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/funds")
public class NodeController {

    @Autowired
    private NodeService nodeService;

    @PostMapping("/create")
    public ResponseEntity<NodeCreationResponse> createNode(@RequestBody NodeRequest request) {
        NodeCreationResponse response = nodeService.createNode(
                request.getNodeKey(),
                request.getName(),
                request.getAmount(),
                request.getParentKey(),
                request.getType()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/get/{nodeKey}")
    public ResponseEntity<?> getNode(@PathVariable String nodeKey) {
        try{
            Node node = nodeService.getNodeByKey(nodeKey);
            return ResponseEntity.ok(new NodeDto(node));
        }catch (Exception e){
            return ResponseEntity.status(404).body("Node not found: " + e.getMessage());
        }
    }

    @GetMapping("/getAll")
    public ResponseEntity<?> getNodes() {
        try {
            List<Node> nodes = nodeService.getAllNode();
            List<NodeDto> nodeDtos = nodes.stream()
                    .filter(node -> node.getParent() == null)  // get root nodes only (if applicable)
                    .map(NodeDto::new)
                    .collect(Collectors.toList());

            com.fisec_sse.dto.DTOwrapperNodes response = new com.fisec_sse.dto.DTOwrapperNodes();
            response.setNodes(nodeDtos);

            DTOwrapperNodes.Metadata metadata = new DTOwrapperNodes.Metadata();
            metadata.setLastUpdated(Instant.now());
            metadata.setTotalNodes(nodes.size());
            metadata.setMaxDepth(calculateMaxDepth(nodeDtos));

            response.setMetadata(metadata);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(404).body("Nodes are not found: " + e.getMessage());
        }
    }

    private int calculateMaxDepth(List<NodeDto> nodes) {
        if (nodes == null || nodes.isEmpty()) return 0;
        int maxChildDepth = 0;
        for (NodeDto node : nodes) {
            int childDepth = calculateMaxDepth(node.getChildren());
            if (childDepth > maxChildDepth) maxChildDepth = childDepth;
        }
        return maxChildDepth + 1;
    }

    @DeleteMapping("/delete/{nodeKey}")
    public ResponseEntity<?> deleteNode(@PathVariable String nodeKey) {
        try {
            NodeDeletionResponse response = nodeService.deleteNodeByKey(nodeKey);
            return ResponseEntity.ok(response);
        } catch (NodeNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "error", "Internal error occurred"));
        }
    }


    @GetMapping("/{nodeKey}/children")
    public ResponseEntity<List<NodeDto>> getChildren(@PathVariable String nodeKey) {
        List<Node> children = nodeService.getChildren(nodeKey);
        List<NodeDto> dtoList = children.stream().map(NodeDto::new).collect(Collectors.toList());
        return ResponseEntity.ok(dtoList);
    }


    @PutMapping("/nodes/{nodeKey}")
    public ResponseEntity<?> updateNode(
            @PathVariable String nodeKey,
            @RequestBody NodeUpdateDto request
    ) {
        NodeCreationResponse updated = nodeService.updateNode(
                nodeKey,
                request.getName(),
                request.getAmount(),
                request.getType()
        );
        return ResponseEntity.ok(updated);
    }


}


