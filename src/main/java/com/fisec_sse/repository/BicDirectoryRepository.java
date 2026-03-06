package com.fisec_sse.repository;

import com.fisec_sse.entity.BicDirectory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BicDirectoryRepository
        extends JpaRepository<BicDirectory, Long> {


    Optional<BicDirectory> findByBic(String bic);

    boolean existsByBic(String bic);

    @Query("SELECT b.bic FROM BicDirectory b")
    List<String> findAllBics();
}