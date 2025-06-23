package com.fisec_sse.dto;

import com.fisec_sse.entity.Node;
import lombok.Data;

import java.util.List;
import java.util.stream.Collectors;

@Data
public class NodeDto {

    private Long id;
    private String nodeKey;
    private String name;
    private Double amount;
    private String parentKey;
    private List<NodeDto> children;

    public NodeDto(Node node, boolean includeChildren) {
        this.id = node.getId();
        this.nodeKey = node.getNodeKey();
        this.name = node.getName();
        this.amount = node.getAmount();
        this.parentKey = node.getParent() != null ? node.getParent().getNodeKey() : null;

        if (includeChildren && node.getChildren() != null) {
            this.children = node.getChildren()
                    .stream()
                    .map(child -> new NodeDto(child, false)) // Only one level deep
                    .collect(Collectors.toList());
        }
    }

    public NodeDto(Node node) {
        this(node, true); // default behavior includes children
    }
}



