package com.example.delivery.infrastructure.courier;

import com.example.delivery.domain.courier.Courier;
import com.example.delivery.domain.courier.CourierId;
import com.example.delivery.domain.courier.CourierRepository;
import com.example.delivery.infrastructure.courier.jpa.JpaCourierEntity;
import com.example.delivery.infrastructure.courier.jpa.JpaCourierRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class DbCourierRepository implements CourierRepository {

    private final JpaCourierRepository jpaCourierRepository;

    public DbCourierRepository(JpaCourierRepository jpaCourierRepository) {
        this.jpaCourierRepository = jpaCourierRepository;
    }

    @Override
    public Optional<Courier> findById(CourierId courierId) {
        return jpaCourierRepository.findById(courierId.id())
                .map(JpaCourierEntity::toDomain);
    }

    @Override
    public Courier save(Courier courier) {
        JpaCourierEntity entity = JpaCourierEntity.fromDomain(courier);
        return jpaCourierRepository.save(entity).toDomain();
    }
}
