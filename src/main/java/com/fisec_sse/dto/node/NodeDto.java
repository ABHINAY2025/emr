    package com.fisec_sse.dto.node;

    import com.fisec_sse.entity.Node;
    import lombok.Data;

    import java.util.Collections;
    import java.util.List;
    import java.util.stream.Collectors;

    @Data
    public class NodeDto {

        private Long id;
        private String key;
        private String nodeKey;
        private String name;
        private Double amount;
        private String parentKey;
        private String type;
        private Integer level;
        private String currency;  // new field
        private String status;    // new field
        private List<NodeDto> children;

        public NodeDto(Node node, boolean includeChildren) {
            this.id = node.getId();
            this.key = node.getNodeKey();
            this.nodeKey = node.getNodeKey();
            this.name = node.getName();
            this.amount = node.getAmount();
            this.parentKey = node.getParent() != null ? node.getParent().getNodeKey() : null;
            this.type = node.getType();
            this.level = node.getLevel();

            // set new fields
            this.currency = node.getCurrency();
            this.status = node.getStatus();

            if (includeChildren) {
                List<Node> childNodes = node.getChildren() != null ? node.getChildren() : Collections.emptyList();
                this.children = childNodes.stream()
                        .map(child -> new NodeDto(child, true))
                        .collect(Collectors.toList());
            } else {
                this.children = Collections.emptyList();
            }
        }

        public NodeDto(Node node) {
            this(node, true);
        }
    }
