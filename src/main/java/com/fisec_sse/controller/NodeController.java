package com.fisec_sse.controller;

import com.fisec_sse.dto.NodeDto;
import com.fisec_sse.dto.NodeRequest;
import com.fisec_sse.entity.Node;
import com.fisec_sse.service.NodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/funds")
public class NodeController {

    @Autowired
    private NodeService nodeService;

    @PostMapping("/create")
    public ResponseEntity<NodeDto> createNode(@RequestBody NodeRequest request) {
        Node node = nodeService.createNode(request.getNodeKey(), request.getName(), request.getAmount(), request.getParentKey());
        return ResponseEntity.ok(new NodeDto(node));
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
                    .map(NodeDto::new)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(nodeDtos);
        } catch (Exception e) {
            return ResponseEntity.status(404).body("Nodes are not found: " + e.getMessage());
        }
    }

    @DeleteMapping("/delete/{nodeKey}")
    public ResponseEntity<String> deleteNode(@PathVariable String nodeKey) {
        try{
            nodeService.deleteNodeByKey(nodeKey);
            return ResponseEntity.ok("Node and its children deleted successfully.");
        }catch (Exception e){
            return ResponseEntity.status(404).body("Node not found: " + e.getMessage());
        }

    }

    @GetMapping("/{nodeKey}/children")
    public ResponseEntity<List<NodeDto>> getChildren(@PathVariable String nodeKey) {
        List<Node> children = nodeService.getChildren(nodeKey);
        List<NodeDto> dtoList = children.stream().map(NodeDto::new).collect(Collectors.toList());
        return ResponseEntity.ok(dtoList);
    }

}


