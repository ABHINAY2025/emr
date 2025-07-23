package com.fisec_sse.repository;

import com.fisec_sse.entity.Node;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NodeRepository  extends JpaRepository<Node, Long> {

    List<Node> findByParentId(Long parentId);

    Optional<Node> findByNodeKey(String nodeKey);

    List<Node> findByParent_NodeKey(String parentKey);

    // Add this method to fetch a node along with its immediate children eagerly
    @Query("SELECT n FROM Node n LEFT JOIN FETCH n.children WHERE n.nodeKey = :nodeKey")
    Optional<Node> findWithChildrenByNodeKey(@Param("nodeKey") String nodeKey);
}
