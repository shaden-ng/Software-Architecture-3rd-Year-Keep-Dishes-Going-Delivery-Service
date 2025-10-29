package com.example.delivery.infrastructure.courier.jpa;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface JpaCourierRepository extends JpaRepository<JpaCourierEntity, UUID> {
}


