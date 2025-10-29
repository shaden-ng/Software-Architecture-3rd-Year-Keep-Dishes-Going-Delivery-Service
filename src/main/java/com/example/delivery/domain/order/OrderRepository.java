package com.example.delivery.domain.order;

import org.jmolecules.ddd.annotation.Repository;

import java.util.Optional;

@Repository
public interface OrderRepository {
    Optional<Order> findById(OrderId orderId);
    Order save(Order order);
    boolean existsByActiveOrder(OrderId orderId);

}
