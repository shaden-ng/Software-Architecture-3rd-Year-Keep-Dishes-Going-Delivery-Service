package com.example.delivery.infrastructure.payout.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaPayoutRepository extends JpaRepository<JpaPayoutEntity, UUID> {
}

