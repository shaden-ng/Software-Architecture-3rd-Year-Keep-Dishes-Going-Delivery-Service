package com.example.delivery.infrastructure.order;

import com.example.delivery.domain.order.Order;
import com.example.delivery.domain.order.OrderId;
import com.example.delivery.domain.order.OrderRepository;
import com.example.delivery.infrastructure.order.jpa.JpaOrderEntity;
import com.example.delivery.infrastructure.order.jpa.JpaOrderRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class DbOrderRepository implements OrderRepository {

    private final JpaOrderRepository jpaOrderRepository;

    public DbOrderRepository(JpaOrderRepository jpaOrderRepository) {
        this.jpaOrderRepository = jpaOrderRepository;
    }

    @Override
    public Optional<Order> findById(OrderId orderId) {
        return jpaOrderRepository.findById(orderId.id())
                .map(JpaOrderEntity::toDomain);
    }

    @Override
    public Order save(Order order) {
        JpaOrderEntity entity = JpaOrderEntity.fromDomain(order);
        return jpaOrderRepository.save(entity).toDomain();
    }

    @Override
    public boolean existsByActiveOrder(OrderId orderId) {
        return jpaOrderRepository.existsByIdAndCourierIsNotNull(orderId.id());
    }
}
