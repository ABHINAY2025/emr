package com.fisec_sse.repository;

import com.fisec_sse.entity.Gold_Layer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface Gold_Repository extends JpaRepository<Gold_Layer, Long> {
}
