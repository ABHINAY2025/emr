package com.fisec_sse.repository;

import com.fisec_sse.entity.PredictionResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PredictionRepository extends JpaRepository<PredictionResponse, Integer> {
    // Optional: get the latest prediction
    PredictionResponse findTopByOrderByCreatedAtDesc();
}

