package com.fisec_sse.repository;

import com.fisec_sse.entity.BicDirectory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BicDirectoryRepository
        extends JpaRepository<BicDirectory, Long> {


    Optional<BicDirectory> findByBic(String bic);

    boolean existsByBic(String bic);
}