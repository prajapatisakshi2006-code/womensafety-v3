package com.saferoute.backend.repository;

import com.saferoute.backend.entity.SosEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface SosEventRepository extends JpaRepository<SosEvent, Long> {
    List<SosEvent> findAllByOrderByCreatedAtDesc();
    List<SosEvent> findByUserIdOrderByCreatedAtDesc(UUID userId);
    List<SosEvent> findByCreatedAtAfterOrderByCreatedAtDesc(OffsetDateTime after);
    long countByCreatedAtAfter(OffsetDateTime after);
}
