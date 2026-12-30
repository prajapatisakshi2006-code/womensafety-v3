package com.saferoute.backend.repository;

import com.saferoute.backend.entity.SafeSpot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SafeSpotRepository extends JpaRepository<SafeSpot, Long> {
    List<SafeSpot> findByActiveTrue();
    List<SafeSpot> findByTypeAndActiveTrue(String type);
    List<SafeSpot> findByType(String type);
}
