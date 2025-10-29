package com.example.delivery.infrastructure.order.jpa;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface JpaOrderRepository extends JpaRepository<JpaOrderEntity, UUID> {
    boolean existsByIdAndCourierIsNotNull(UUID id);
}

