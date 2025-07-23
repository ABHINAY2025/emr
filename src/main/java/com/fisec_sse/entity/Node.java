package com.fisec_sse.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
public class Node {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String nodeKey;

    private String name;
    private Double amount;
    private String type;

    private String currency;
    private String status;


    private Integer level;


    @CreationTimestamp
    private Instant createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    @JsonBackReference
    private Node parent;


    @Temporal(TemporalType.TIMESTAMP)
    private Instant updatedAt;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true,fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<Node> children = new ArrayList<>();

    public Node() {}

    public Node(String nodeKey, String name, Double amount, Node parent, String type) {
        this.nodeKey = nodeKey;
        this.name = name;
        this.amount = amount;
        this.parent = parent;
        this.type = type;
        this.level = (parent != null && parent.getLevel() != null) ? parent.getLevel() + 1 : 1;
    }

}
