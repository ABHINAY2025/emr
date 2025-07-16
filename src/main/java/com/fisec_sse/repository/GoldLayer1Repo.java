package com.fisec_sse.repository;

import com.fisec_sse.entity.GoldLayer1;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface GoldLayer1Repo extends JpaRepository<GoldLayer1, Long> {

        @Query("SELECT COALESCE(MAX(g.id), 0) FROM GoldLayer1 g")
        int findMaxId();
}
