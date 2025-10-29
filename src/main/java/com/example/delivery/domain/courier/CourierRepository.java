package com.example.delivery.domain.courier;

import org.jmolecules.ddd.annotation.Repository;

import java.util.Optional;

@Repository
public interface CourierRepository {
    Optional<Courier> findById(CourierId courierId);
    Courier save(Courier courier);

}
