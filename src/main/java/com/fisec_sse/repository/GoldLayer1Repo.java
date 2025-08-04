package com.fisec_sse.repository;

import com.fisec_sse.entity.GoldLayer1;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;


@Repository
public interface GoldLayer1Repo extends JpaRepository<GoldLayer1, Long> {

        // @Query("SELECT COALESCE(MAX(g.id), 0) FROM GoldLayer1 g")
        // int findMaxId();


        List<GoldLayer1> findByCredtmBetween(LocalDateTime startOfDay, LocalDateTime endOfDay);


        List<GoldLayer1> findByCdtrName(String counterpartyName);
}