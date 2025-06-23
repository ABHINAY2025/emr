package com.fisec_sse.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Entity
public class Node {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String nodeKey;  // custom string identifier

    private String name;
    private Double amount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Node parent;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL)
    private List<Node> children = new ArrayList<>();

    public Node() {}

    public Node(String nodeKey, String name, Double amount, Node parent) {
        this.nodeKey = nodeKey;
        this.name = name;
        this.amount = amount;
        this.parent = parent;
    }

    // Getters and Setters
}




